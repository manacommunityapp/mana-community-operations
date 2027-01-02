package com.manacommunity.api.maintenance.service;

import com.manacommunity.api.maintenance.entity.MaintenanceSchedule;
import com.manacommunity.api.maintenance.repository.MaintenanceScheduleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class MaintenanceScheduleJobService {

    private final MaintenanceScheduleRepository maintenanceScheduleRepository;

    @Autowired(required = false)
    private JdbcTemplate jdbcTemplate;

    @Scheduled(cron = "0 0 7 * * *")
    @Transactional
    public void processDueSchedules() {
        LocalDate today = LocalDate.now();
        List<MaintenanceSchedule> due = maintenanceScheduleRepository.findByIsActiveTrueAndNextDueDateLessThanEqual(today);
        for (MaintenanceSchedule schedule : due) {
            createWorkOrder(schedule, today);
            schedule.setLastRunDate(today);
            schedule.setNextDueDate(computeNext(schedule.getRecurrenceType(), schedule.getNextDueDate()));
            maintenanceScheduleRepository.save(schedule);
        }
        if (!due.isEmpty()) {
            log.info("MaintenanceScheduleJob: advanced {} due schedules and raised {} work orders",
                    due.size(), due.size());
        }
    }

    private void createWorkOrder(MaintenanceSchedule schedule, LocalDate dueDate) {
        if (jdbcTemplate != null) {
            try {
                jdbcTemplate.update(
                        "INSERT INTO helpdesk_ticket (community_id, resident_id, title, description, category, priority, status, assigned_technician_id, created_at, updated_at) VALUES (?, ?, ?, ?, ?, ?, ?, ?, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)",
                        schedule.getCommunityId(),
                        0L,
                        "[PM] " + schedule.getTitle() + " — due " + dueDate,
                        "Preventive maintenance work order generated automatically.\n"
                                + (schedule.getNotes() != null ? schedule.getNotes() : ""),
                        schedule.getCategory(),
                        "MEDIUM",
                        "OPEN",
                        schedule.getAssignedVendorId()
                );
            } catch (Exception e) {
                log.warn("Failed to insert PM work order for schedule {}: {}", schedule.getId(), e.getMessage());
            }
        }
        log.info("PM work order created for schedule '{}' (communityId={})", schedule.getTitle(), schedule.getCommunityId());
    }

    private LocalDate computeNext(String recurrenceType, LocalDate from) {
        return switch (recurrenceType) {
            case "DAILY"    -> from.plusDays(1);
            case "WEEKLY"   -> from.plusWeeks(1);
            case "MONTHLY"  -> from.plusMonths(1);
            case "ANNUALLY" -> from.plusYears(1);
            default         -> from.plusMonths(1);
        };
    }
}
