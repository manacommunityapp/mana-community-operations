package com.manacommunity.operations.mw;

import com.manacommunity.operations.mw.entity.MwDutyHandover;
import com.manacommunity.operations.mw.entity.MwForecastConfig;
import com.manacommunity.operations.mw.entity.MwForecastSnapshot;
import com.manacommunity.operations.mw.entity.MwPoolListing;
import com.manacommunity.operations.mw.repository.MwDutyHandoverRepository;
import com.manacommunity.operations.mw.repository.MwForecastConfigRepository;
import com.manacommunity.operations.mw.repository.MwForecastProjectionRepository;
import com.manacommunity.operations.mw.repository.MwForecastSnapshotRepository;
import com.manacommunity.operations.mw.repository.MwOperationalAssignmentRepository;
import com.manacommunity.operations.mw.repository.MwPoolListingRepository;
import com.manacommunity.operations.mw.service.MwForecastingService;
import com.manacommunity.operations.mw.service.MwHandoverService;
import com.manacommunity.operations.service.HrEmployeeService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.security.access.AccessDeniedException;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MwSecurityAndSchedulerTest {

    @Mock
    private JdbcTemplate jdbcTemplate;
    @Mock
    private MwDutyHandoverRepository handoverRepo;
    @Mock
    private MwForecastConfigRepository configRepo;
    @Mock
    private MwForecastSnapshotRepository snapshotRepo;
    @Mock
    private MwForecastProjectionRepository projectionRepo;
    @Mock
    private MwPoolListingRepository poolListingRepo;
    @Mock
    private MwOperationalAssignmentRepository assignmentRepo;

    @Test
    void hrEmployeeServiceRejectsNonMemberAndNonManager() {
        HrEmployeeService service = new HrEmployeeService(jdbcTemplate);

        when(jdbcTemplate.query(anyString(), any(RowMapper.class), eq(10L), eq(99L)))
                .thenReturn(List.of());
        assertThrows(AccessDeniedException.class, () -> service.resolveAndVerifyMembership(10L, 99L));

        when(jdbcTemplate.query(anyString(), any(RowMapper.class), eq(10L), eq(50L)))
                .thenReturn(List.of(501L));
        assertEquals(501L, service.resolveAndVerifyMembership(10L, 50L));

        when(jdbcTemplate.queryForObject(anyString(), eq(Integer.class), eq(10L), eq(501L)))
                .thenReturn(0);
        assertThrows(AccessDeniedException.class, () -> service.verifyManagerAccess(10L, 50L));

        when(jdbcTemplate.queryForObject(anyString(), eq(Integer.class), eq(10L), eq(501L)))
                .thenReturn(1);
        assertDoesNotThrow(() -> service.verifyManagerAccess(10L, 50L));
    }

    @Test
    void acknowledgeHandoverRequiresDesignatedRecipient() {
        MwHandoverService service = new MwHandoverService(handoverRepo);
        MwDutyHandover handover = MwDutyHandover.builder()
                .id(7L)
                .organizationId(10L)
                .handoverFromId(100L)
                .handoverToId(200L)
                .acknowledged(false)
                .build();
        when(handoverRepo.findById(7L)).thenReturn(Optional.of(handover));

        assertThrows(AccessDeniedException.class, () -> service.acknowledgeHandover(10L, 7L, 300L));

        when(handoverRepo.save(any(MwDutyHandover.class))).thenAnswer(inv -> inv.getArgument(0));
        MwDutyHandover acked = service.acknowledgeHandover(10L, 7L, 200L);
        assertTrue(acked.getAcknowledged());
        assertNotNull(acked.getAcknowledgedAt());
    }

    @Test
    void weeklyAutoSnapshotCapturesPoolSnapshotWhenEnabled() {
        MwForecastingService service = new MwForecastingService(
                configRepo, snapshotRepo, projectionRepo, poolListingRepo, assignmentRepo);
        LocalDate lastMonday = LocalDate.now().minusWeeks(1).with(DayOfWeek.MONDAY);

        when(configRepo.findByAutoSnapshotEnabledTrue()).thenReturn(List.of(
                MwForecastConfig.builder().organizationId(10L).autoSnapshotEnabled(true).build()
        ));
        when(poolListingRepo.findByOrganizationIdOrderByShiftDateAsc(10L)).thenReturn(List.of(
                MwPoolListing.builder()
                        .organizationId(10L)
                        .shiftDate(lastMonday.plusDays(1))
                        .maxWorkers(5)
                        .acceptedCount(3)
                        .payRate(new BigDecimal("250.00"))
                        .build()
        ));
        when(assignmentRepo.findByOrganizationIdAndSourceModuleOrderByAssignedAtDesc(eq(10L), anyString()))
                .thenReturn(List.of());
        when(snapshotRepo.findByOrganizationIdAndWeekStartDateAndSourceModule(10L, lastMonday, "POOL"))
                .thenReturn(Optional.empty());
        when(snapshotRepo.save(any(MwForecastSnapshot.class))).thenAnswer(inv -> inv.getArgument(0));

        service.runWeeklyAutoSnapshots();

        verify(snapshotRepo).save(argThat(snap ->
                snap.getOrganizationId().equals(10L)
                        && "POOL".equals(snap.getSourceModule())
                        && snap.getDemandUnits() == 5
                        && snap.getFulfilledUnits() == 3));
    }
}
