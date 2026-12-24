package com.manacommunity.operations.mw.service;

import com.manacommunity.operations.mw.dto.CreateSnapshotRequest;
import com.manacommunity.operations.mw.dto.UpdateForecastConfigRequest;
import com.manacommunity.operations.mw.entity.MwForecastConfig;
import com.manacommunity.operations.mw.entity.MwForecastProjection;
import com.manacommunity.operations.mw.entity.MwForecastSnapshot;
import com.manacommunity.operations.mw.entity.MwOperationalAssignment;
import com.manacommunity.operations.mw.entity.MwPoolListing;
import com.manacommunity.operations.mw.repository.MwForecastConfigRepository;
import com.manacommunity.operations.mw.repository.MwForecastProjectionRepository;
import com.manacommunity.operations.mw.repository.MwForecastSnapshotRepository;
import com.manacommunity.operations.mw.repository.MwOperationalAssignmentRepository;
import com.manacommunity.operations.mw.repository.MwPoolListingRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class MwForecastingService {

    private final MwForecastConfigRepository configRepo;
    private final MwForecastSnapshotRepository snapshotRepo;
    private final MwForecastProjectionRepository projectionRepo;
    private final MwPoolListingRepository poolListingRepo;
    private final MwOperationalAssignmentRepository assignmentRepo;

    public MwForecastConfig getOrCreateConfig(Long orgId) {
        return configRepo.findByOrganizationId(orgId)
                .orElseGet(() -> configRepo.save(MwForecastConfig.builder().organizationId(orgId).build()));
    }

    public MwForecastConfig updateConfig(Long orgId, UpdateForecastConfigRequest req) {
        MwForecastConfig config = getOrCreateConfig(orgId);
        if (req.getHorizonWeeks() != null) config.setHorizonWeeks(req.getHorizonWeeks());
        if (req.getMinWorkersPerShift() != null) config.setMinWorkersPerShift(req.getMinWorkersPerShift());
        if (req.getPeakDayMultiplier() != null) config.setPeakDayMultiplier(req.getPeakDayMultiplier());
        if (req.getSourceModules() != null) config.setSourceModules(req.getSourceModules());
        if (req.getAutoSnapshotEnabled() != null) config.setAutoSnapshotEnabled(req.getAutoSnapshotEnabled());
        return configRepo.save(config);
    }

    public MwForecastSnapshot upsertSnapshot(Long orgId, CreateSnapshotRequest req) {
        MwForecastSnapshot snapshot = snapshotRepo
                .findByOrganizationIdAndWeekStartDateAndSourceModule(orgId, req.getWeekStartDate(), req.getSourceModule())
                .orElse(MwForecastSnapshot.builder()
                        .organizationId(orgId)
                        .weekStartDate(req.getWeekStartDate())
                        .sourceModule(req.getSourceModule())
                        .build());
        snapshot.setDemandUnits(req.getDemandUnits());
        snapshot.setFulfilledUnits(req.getFulfilledUnits());
        snapshot.setAvgPayRate(req.getAvgPayRate());
        snapshot.setWorkerCount(req.getWorkerCount());
        snapshot.setNotes(req.getNotes());
        return snapshotRepo.save(snapshot);
    }

    public List<MwForecastSnapshot> getSnapshots(Long orgId) {
        return snapshotRepo.findByOrganizationIdOrderByWeekStartDateDesc(orgId);
    }

    /**
     * Trend-based projection: 4-week rolling average per module,
     * peak multiplier applied beyond week 2, confidence -10% per week out.
     */
    public List<MwForecastProjection> generateProjections(Long orgId) {
        MwForecastConfig config = getOrCreateConfig(orgId);
        LocalDate since = LocalDate.now().minusWeeks(4);
        List<MwForecastSnapshot> recentSnapshots = snapshotRepo.findRecent(orgId, since);

        Map<String, List<MwForecastSnapshot>> byModule = recentSnapshots.stream()
                .collect(Collectors.groupingBy(MwForecastSnapshot::getSourceModule));

        projectionRepo.deleteByOrganizationIdAndProjectedWeekAfter(orgId, LocalDate.now().minusDays(1));

        List<MwForecastProjection> projections = new ArrayList<>();
        int horizon = config.getHorizonWeeks() != null ? config.getHorizonWeeks() : 4;

        for (Map.Entry<String, List<MwForecastSnapshot>> entry : byModule.entrySet()) {
            String module = entry.getKey();
            List<MwForecastSnapshot> snapshots = entry.getValue();
            if (snapshots.isEmpty()) continue;

            double avgDemand = snapshots.stream()
                    .mapToInt(MwForecastSnapshot::getDemandUnits)
                    .average().orElse(0);

            for (int w = 1; w <= horizon; w++) {
                LocalDate projectedWeek = LocalDate.now().plusWeeks(w);
                double multiplier = (w > 2 && config.getPeakDayMultiplier() != null)
                        ? config.getPeakDayMultiplier().doubleValue() : 1.0;
                double projected = avgDemand * multiplier;
                int confidence = Math.max(30, 80 - (w - 1) * 10);

                MwForecastProjection proj = projectionRepo.save(MwForecastProjection.builder()
                        .organizationId(orgId)
                        .projectedWeek(projectedWeek)
                        .sourceModule(module)
                        .projectedDemand((int) Math.round(projected))
                        .confidencePct(confidence)
                        .build());
                projections.add(proj);
            }
        }
        return projections;
    }

    public List<MwForecastProjection> getProjections(Long orgId) {
        return projectionRepo.findByOrganizationIdOrderByProjectedWeekAsc(orgId);
    }

    public Map<String, Object> getForecastSummary(Long orgId) {
        MwForecastConfig config = getOrCreateConfig(orgId);
        List<MwForecastSnapshot> snapshots = snapshotRepo.findByOrganizationIdOrderByWeekStartDateDesc(orgId);
        List<MwForecastProjection> projections = projectionRepo.findByOrganizationIdOrderByProjectedWeekAsc(orgId);

        Map<String, Integer> gapByModule = new LinkedHashMap<>();
        for (MwForecastSnapshot s : snapshots) {
            gapByModule.merge(s.getSourceModule(),
                    s.getDemandUnits() - s.getFulfilledUnits(), Integer::sum);
        }

        Map<String, Object> summary = new LinkedHashMap<>();
        summary.put("config", config);
        summary.put("recentSnapshots", snapshots.stream().limit(12).collect(Collectors.toList()));
        summary.put("projections", projections);
        summary.put("gapByModule", gapByModule);
        return summary;
    }

    /**
     * Weekly automated snapshot capture for organizations with autoSnapshotEnabled = true.
     */
    @Scheduled(cron = "0 0 1 * * MON")
    public void runWeeklyAutoSnapshots() {
        List<MwForecastConfig> enabledConfigs = configRepo.findByAutoSnapshotEnabledTrue();
        if (enabledConfigs.isEmpty()) {
            return;
        }
        LocalDate weekStart = LocalDate.now().minusWeeks(1).with(DayOfWeek.MONDAY);
        LocalDate weekEnd = weekStart.plusDays(6);
        LocalDateTime startDt = weekStart.atStartOfDay();
        LocalDateTime endDt = weekEnd.plusDays(1).atStartOfDay();

        for (MwForecastConfig config : enabledConfigs) {
            Long orgId = config.getOrganizationId();
            try {
                capturePoolSnapshot(orgId, weekStart, weekEnd);
                captureAssignmentSnapshot(orgId, weekStart, startDt, endDt, "MANA_FRESH");
                captureAssignmentSnapshot(orgId, weekStart, startDt, endDt, "MANA_HOMES");
                captureAssignmentSnapshot(orgId, weekStart, startDt, endDt, "MANA_SPORTS");
                captureAssignmentSnapshot(orgId, weekStart, startDt, endDt, "JOBS");
            } catch (Exception ex) {
                log.warn("Auto-snapshot failed for orgId={}: {}", orgId, ex.getMessage());
            }
        }
    }

    private void capturePoolSnapshot(Long orgId, LocalDate weekStart, LocalDate weekEnd) {
        List<MwPoolListing> listings = poolListingRepo.findByOrganizationIdOrderByShiftDateAsc(orgId).stream()
                .filter(l -> l.getShiftDate() != null && !l.getShiftDate().isBefore(weekStart) && !l.getShiftDate().isAfter(weekEnd))
                .toList();
        if (listings.isEmpty()) return;

        int demand = listings.stream().mapToInt(l -> l.getMaxWorkers() != null ? l.getMaxWorkers() : 0).sum();
        int fulfilled = listings.stream().mapToInt(l -> l.getAcceptedCount() != null ? l.getAcceptedCount() : 0).sum();
        double avgPay = listings.stream()
                .map(MwPoolListing::getPayRate)
                .filter(Objects::nonNull)
                .mapToDouble(BigDecimal::doubleValue)
                .average()
                .orElse(0.0);

        CreateSnapshotRequest req = new CreateSnapshotRequest();
        req.setWeekStartDate(weekStart);
        req.setSourceModule("POOL");
        req.setDemandUnits(demand);
        req.setFulfilledUnits(fulfilled);
        req.setAvgPayRate(BigDecimal.valueOf(avgPay));
        req.setWorkerCount(fulfilled);
        req.setNotes("Auto-captured weekly snapshot");
        upsertSnapshot(orgId, req);
    }

    private void captureAssignmentSnapshot(Long orgId, LocalDate weekStart, LocalDateTime startDt, LocalDateTime endDt, String module) {
        List<MwOperationalAssignment> assignments = assignmentRepo.findByOrganizationIdAndSourceModuleOrderByAssignedAtDesc(orgId, module).stream()
                .filter(a -> a.getAssignedAt() != null && !a.getAssignedAt().isBefore(startDt) && a.getAssignedAt().isBefore(endDt))
                .toList();
        if (assignments.isEmpty()) return;

        int demand = assignments.size();
        int fulfilled = (int) assignments.stream().filter(a -> "COMPLETED".equalsIgnoreCase(a.getStatus())).count();
        int workers = (int) assignments.stream().map(MwOperationalAssignment::getEmployeeId).filter(Objects::nonNull).distinct().count();

        CreateSnapshotRequest req = new CreateSnapshotRequest();
        req.setWeekStartDate(weekStart);
        req.setSourceModule(module);
        req.setDemandUnits(demand);
        req.setFulfilledUnits(fulfilled);
        req.setWorkerCount(workers);
        req.setNotes("Auto-captured weekly snapshot");
        upsertSnapshot(orgId, req);
    }
}
