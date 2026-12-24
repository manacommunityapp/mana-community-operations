package com.manacommunity.operations.mw;

import com.manacommunity.operations.mw.dto.CompleteAssignmentRequest;
import com.manacommunity.operations.mw.dto.CreateOperationalAssignmentRequest;
import com.manacommunity.operations.mw.entity.MwIntegrationConfig;
import com.manacommunity.operations.mw.entity.MwOperationalAssignment;
import com.manacommunity.operations.mw.repository.MwIntegrationConfigRepository;
import com.manacommunity.operations.mw.repository.MwOperationalAssignmentRepository;
import com.manacommunity.operations.mw.service.MwEcosystemIntegrationService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MwEcosystemIntegrationServiceTest {

    @Mock
    private MwOperationalAssignmentRepository assignmentRepo;
    @Mock
    private MwIntegrationConfigRepository configRepo;

    @Test
    void rejectsDisabledIntegrationAndCreatesWhenEnabled() {
        MwEcosystemIntegrationService service = new MwEcosystemIntegrationService(assignmentRepo, configRepo);

        when(configRepo.findByOrganizationId(10L)).thenReturn(Optional.of(
                MwIntegrationConfig.builder().organizationId(10L).homesEnabled(false).sportsEnabled(true).build()
        ));

        CreateOperationalAssignmentRequest req = new CreateOperationalAssignmentRequest();
        req.setSourceModule(MwEcosystemIntegrationService.MODULE_HOMES);
        req.setSourceRefId(500L);
        req.setEmployeeId(21L);
        req.setIncentiveAmount(new BigDecimal("150.00"));

        assertThrows(IllegalStateException.class,
                () -> service.createAssignment(10L, MwEcosystemIntegrationService.MODULE_HOMES, req));

        when(assignmentRepo.findBySourceModuleAndSourceRefId(MwEcosystemIntegrationService.MODULE_SPORTS, 500L))
                .thenReturn(Optional.empty());
        when(assignmentRepo.save(any(MwOperationalAssignment.class))).thenAnswer(inv -> {
            MwOperationalAssignment a = inv.getArgument(0);
            a.setId(91L);
            return a;
        });

        MwOperationalAssignment created = service.createAssignment(10L, MwEcosystemIntegrationService.MODULE_SPORTS, req);
        assertEquals(MwEcosystemIntegrationService.MODULE_SPORTS, created.getSourceModule());
        assertEquals("EVENT_STAFF", created.getAssignmentType());

        when(assignmentRepo.findById(91L)).thenReturn(Optional.of(created));
        CompleteAssignmentRequest completeReq = new CompleteAssignmentRequest();
        completeReq.setPerformanceScore(5);
        MwOperationalAssignment completed = service.completeAssignment(
                10L, MwEcosystemIntegrationService.MODULE_SPORTS, 91L, completeReq);
        assertEquals("COMPLETED", completed.getStatus());
        assertEquals(5, completed.getPerformanceScore());
    }
}
