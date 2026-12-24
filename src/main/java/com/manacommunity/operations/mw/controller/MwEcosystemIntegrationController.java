package com.manacommunity.operations.mw.controller;

import com.manacommunity.common.user.model.AppUser;
import com.manacommunity.common.user.security.UserPrincipal;
import com.manacommunity.operations.common.OperationsIdempotencyService;
import com.manacommunity.operations.mw.dto.CompleteAssignmentRequest;
import com.manacommunity.operations.mw.dto.CreateOperationalAssignmentRequest;
import com.manacommunity.operations.mw.entity.MwOperationalAssignment;
import com.manacommunity.operations.mw.service.MwEcosystemIntegrationService;
import com.manacommunity.operations.service.HrEmployeeService;
import com.manacommunity.operations.service.LoggedInUserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/mw/integrations")
@RequiredArgsConstructor
@PreAuthorize("isAuthenticated()")
public class MwEcosystemIntegrationController {

    private final MwEcosystemIntegrationService ecosystemService;
    private final LoggedInUserService loggedInUserService;
    private final HrEmployeeService employeeService;
    private final OperationsIdempotencyService idempotencyService;

    @PostMapping("/homes/{orgId}/assignments")
    public ResponseEntity<MwOperationalAssignment> createHomesAssignment(
            @PathVariable Long orgId,
            @Valid @RequestBody CreateOperationalAssignmentRequest req,
            @RequestHeader(value = "X-Idempotency-Key", required = false) String idempotencyKey,
            @AuthenticationPrincipal UserPrincipal principal) {
        return createForModule(orgId, MwEcosystemIntegrationService.MODULE_HOMES, req, idempotencyKey, principal);
    }

    @PutMapping("/homes/{orgId}/assignments/{id}/complete")
    public ResponseEntity<MwOperationalAssignment> completeHomesAssignment(
            @PathVariable Long orgId,
            @PathVariable Long id,
            @RequestBody(required = false) CompleteAssignmentRequest req,
            @AuthenticationPrincipal UserPrincipal principal) {
        return completeForModule(orgId, MwEcosystemIntegrationService.MODULE_HOMES, id, req, principal);
    }

    @GetMapping("/homes/{orgId}/assignments")
    public ResponseEntity<List<MwOperationalAssignment>> getHomesAssignments(
            @PathVariable Long orgId,
            @AuthenticationPrincipal UserPrincipal principal) {
        return listForModule(orgId, MwEcosystemIntegrationService.MODULE_HOMES, principal);
    }

    @PostMapping("/sports/{orgId}/assignments")
    public ResponseEntity<MwOperationalAssignment> createSportsAssignment(
            @PathVariable Long orgId,
            @Valid @RequestBody CreateOperationalAssignmentRequest req,
            @RequestHeader(value = "X-Idempotency-Key", required = false) String idempotencyKey,
            @AuthenticationPrincipal UserPrincipal principal) {
        return createForModule(orgId, MwEcosystemIntegrationService.MODULE_SPORTS, req, idempotencyKey, principal);
    }

    @PutMapping("/sports/{orgId}/assignments/{id}/complete")
    public ResponseEntity<MwOperationalAssignment> completeSportsAssignment(
            @PathVariable Long orgId,
            @PathVariable Long id,
            @RequestBody(required = false) CompleteAssignmentRequest req,
            @AuthenticationPrincipal UserPrincipal principal) {
        return completeForModule(orgId, MwEcosystemIntegrationService.MODULE_SPORTS, id, req, principal);
    }

    @GetMapping("/sports/{orgId}/assignments")
    public ResponseEntity<List<MwOperationalAssignment>> getSportsAssignments(
            @PathVariable Long orgId,
            @AuthenticationPrincipal UserPrincipal principal) {
        return listForModule(orgId, MwEcosystemIntegrationService.MODULE_SPORTS, principal);
    }

    private ResponseEntity<MwOperationalAssignment> createForModule(
            Long orgId,
            String module,
            CreateOperationalAssignmentRequest req,
            String idempotencyKey,
            UserPrincipal principal) {
        idempotencyService.checkAndRegister(idempotencyKey);
        AppUser user = loggedInUserService.resolve(principal);
        employeeService.resolveAndVerifyMembership(orgId, user.getId());
        return ResponseEntity.ok(ecosystemService.createAssignment(orgId, module, req));
    }

    private ResponseEntity<MwOperationalAssignment> completeForModule(
            Long orgId,
            String module,
            Long id,
            CompleteAssignmentRequest req,
            UserPrincipal principal) {
        AppUser user = loggedInUserService.resolve(principal);
        employeeService.resolveAndVerifyMembership(orgId, user.getId());
        return ResponseEntity.ok(ecosystemService.completeAssignment(orgId, module, id, req));
    }

    private ResponseEntity<List<MwOperationalAssignment>> listForModule(
            Long orgId,
            String module,
            UserPrincipal principal) {
        AppUser user = loggedInUserService.resolve(principal);
        employeeService.resolveAndVerifyMembership(orgId, user.getId());
        return ResponseEntity.ok(ecosystemService.getOrgAssignments(orgId, module));
    }
}
