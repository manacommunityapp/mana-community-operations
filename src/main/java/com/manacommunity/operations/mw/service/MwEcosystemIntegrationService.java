package com.manacommunity.operations.mw.service;

import com.manacommunity.common.exception.ResourceNotFoundException;
import com.manacommunity.operations.mw.dto.CompleteAssignmentRequest;
import com.manacommunity.operations.mw.dto.CreateOperationalAssignmentRequest;
import com.manacommunity.operations.mw.entity.MwIntegrationConfig;
import com.manacommunity.operations.mw.entity.MwOperationalAssignment;
import com.manacommunity.operations.mw.repository.MwIntegrationConfigRepository;
import com.manacommunity.operations.mw.repository.MwOperationalAssignmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Predicate;

/**
 * Manages operational workforce assignments for Mana Home Services (MANA_HOMES)
 * and Mana Sports (MANA_SPORTS), gated by each organization's integration flags.
 */
@Service
@RequiredArgsConstructor
@Transactional
public class MwEcosystemIntegrationService {

    public static final String MODULE_HOMES = "MANA_HOMES";
    public static final String MODULE_SPORTS = "MANA_SPORTS";

    private static final Map<String, Predicate<MwIntegrationConfig>> ENABLED_CHECKS = Map.of(
            MODULE_HOMES, cfg -> Boolean.TRUE.equals(cfg.getHomesEnabled()),
            MODULE_SPORTS, cfg -> Boolean.TRUE.equals(cfg.getSportsEnabled())
    );

    private final MwOperationalAssignmentRepository assignmentRepo;
    private final MwIntegrationConfigRepository configRepo;

    public MwOperationalAssignment createAssignment(Long orgId, String module, CreateOperationalAssignmentRequest req) {
        String sourceModule = normalizeModule(module);
        MwIntegrationConfig config = configRepo.findByOrganizationId(orgId)
                .orElseThrow(() -> new IllegalStateException(sourceModule + " integration is not configured for org"));

        if (!ENABLED_CHECKS.get(sourceModule).test(config)) {
            throw new IllegalStateException(sourceModule + " integration is not enabled for this org");
        }

        Optional<MwOperationalAssignment> existing = assignmentRepo
                .findBySourceModuleAndSourceRefId(sourceModule, req.getSourceRefId());
        if (existing.isPresent()) {
            return existing.get();
        }

        BigDecimal incentive = req.getIncentiveAmount() != null ? req.getIncentiveAmount() : BigDecimal.ZERO;
        if (incentive.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Incentive amount must be non-negative");
        }

        return assignmentRepo.save(MwOperationalAssignment.builder()
                .organizationId(orgId)
                .sourceModule(sourceModule)
                .sourceRefId(req.getSourceRefId())
                .employeeId(req.getEmployeeId())
                .assignmentType(req.getAssignmentType() != null && !req.getAssignmentType().isBlank()
                        ? req.getAssignmentType()
                        : defaultAssignmentType(sourceModule))
                .incentiveAmount(incentive)
                .notes(req.getNotes())
                .build());
    }

    public MwOperationalAssignment completeAssignment(Long orgId, String module, Long assignmentId, CompleteAssignmentRequest req) {
        String sourceModule = normalizeModule(module);
        MwOperationalAssignment assignment = assignmentRepo.findById(assignmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Assignment not found"));
        if (!assignment.getOrganizationId().equals(orgId) || !sourceModule.equals(assignment.getSourceModule())) {
            throw new AccessDeniedException("Assignment does not belong to this organization or module");
        }
        assignment.setStatus("COMPLETED");
        assignment.setCompletedAt(LocalDateTime.now());
        if (req != null) {
            if (req.getPerformanceScore() != null) {
                assignment.setPerformanceScore(req.getPerformanceScore());
            }
            if (req.getNotes() != null) {
                assignment.setNotes(req.getNotes());
            }
        }
        return assignmentRepo.save(assignment);
    }

    @Transactional(readOnly = true)
    public List<MwOperationalAssignment> getOrgAssignments(Long orgId, String module) {
        return assignmentRepo.findByOrganizationIdAndSourceModuleOrderByAssignedAtDesc(orgId, normalizeModule(module));
    }

    private String normalizeModule(String module) {
        if (!ENABLED_CHECKS.containsKey(module)) {
            throw new IllegalArgumentException("Unsupported ecosystem integration module: " + module);
        }
        return module;
    }

    private String defaultAssignmentType(String module) {
        return MODULE_HOMES.equals(module) ? "SERVICE_JOB" : "EVENT_STAFF";
    }
}
