package com.manacommunity.api.maintenance.scheduler;

import com.manacommunity.api.maintenance.entity.MaintenanceSchedule;
import com.manacommunity.api.maintenance.repository.MaintenanceScheduleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class MaintenanceScheduleAutoTicketScheduler {

    private final MaintenanceScheduleRepository scheduleRepo;

    @Autowired(required = false)
    private JdbcTemplate jdbcTemplate;

    @Scheduled(cron = "0 0 6 * * *")
    @Transactional
    public int generateDueTickets() {
        LocalDate today = LocalDate.now();
        List<MaintenanceSchedule> dueSchedules = scheduleRepo.findByIsActiveTrueAndNextDueDateLessThanEqual(today);

        log.info("[MaintenanceScheduler] Found {} due maintenance schedules on {}", dueSchedules.size(), today);
        int generatedCount = 0;

        for (MaintenanceSchedule schedule : dueSchedules) {
            try {
                if (jdbcTemplate != null) {
                    jdbcTemplate.update(
                            "INSERT INTO helpdesk_ticket (community_id, resident_id, flat_no, tower, title, description, category, priority, status, assigned_technician_id, created_at, updated_at) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)",
                            schedule.getCommunityId(),
                            0L,
                            "COMMON-FACILITY",
                            "ESTATE",
                            "Scheduled Maintenance: " + schedule.getTitle(),
                            "Automated preventive maintenance ticket generated from schedule #" + schedule.getId()
                                    + (schedule.getNotes() != null ? "\nNotes: " + schedule.getNotes() : ""),
                            schedule.getCategory() != null ? schedule.getCategory() : "PREVENTIVE_MAINTENANCE",
                            "MEDIUM",
                            "OPEN",
                            schedule.getAssignedVendorId()
                    );
                }
                generatedCount++;

                LocalDate nextDate = advanceDueDate(schedule.getNextDueDate(), schedule.getRecurrenceType());
                schedule.setNextDueDate(nextDate);
                scheduleRepo.save(schedule);
            } catch (Exception e) {
                log.error("[MaintenanceScheduler] Failed to generate ticket for schedule {}: {}", schedule.getId(), e.getMessage(), e);
            }
        }
        return generatedCount;
    }

    private LocalDate advanceDueDate(LocalDate currentDue, String recurrenceType) {
        if (currentDue == null) currentDue = LocalDate.now();
        if (recurrenceType == null) return currentDue.plusMonths(1);
        return switch (recurrenceType.toUpperCase()) {
            case "DAILY" -> currentDue.plusDays(1);
            case "WEEKLY" -> currentDue.plusWeeks(1);
            case "BIWEEKLY" -> currentDue.plusWeeks(2);
            case "MONTHLY" -> currentDue.plusMonths(1);
            case "QUARTERLY" -> currentDue.plusMonths(3);
            case "HALF_YEARLY" -> currentDue.plusMonths(6);
            case "YEARLY", "ANNUALLY" -> currentDue.plusYears(1);
            default -> currentDue.plusMonths(1);
        };
    }
}
