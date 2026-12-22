package com.manacommunity.operations.communityops.move;

import com.manacommunity.common.user.security.UserPrincipal;
import com.manacommunity.operations.security.OpsTenantSupport;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/move-requests")
@RequiredArgsConstructor
public class MoveRequestController {

    private final MoveRequestService service;

    @PostMapping
    @PreAuthorize("hasAnyRole('RESIDENT','USER','OWNER','TENANT','ADMIN','COMMUNITY_ADMIN','COMMUNITY_MGMT_ADMIN','SUPER_ADMIN')")
    public ResponseEntity<MoveRequest> create(@RequestBody MoveRequestDto req,
            @AuthenticationPrincipal UserPrincipal principal) {
        UserPrincipal caller = OpsTenantSupport.requirePrincipal(principal);
        Long communityId = OpsTenantSupport.resolveCommunityId(caller, null);
        return ResponseEntity.status(201).body(service.createRequest(communityId, caller.getUserId(), req));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','COMMUNITY_ADMIN','COMMUNITY_MGMT_ADMIN','SUPER_ADMIN','OPS_MANAGER','FACILITY_MANAGER','SECURITY_OFFICER')")
    public ResponseEntity<List<MoveRequest>> list(
            @RequestParam(required = false) MoveStatus status,
            @AuthenticationPrincipal UserPrincipal principal) {
        Long communityId = OpsTenantSupport.resolveCommunityId(principal, null);
        return ResponseEntity.ok(service.getForCommunity(communityId, status));
    }

    @GetMapping("/my")
    @PreAuthorize("hasAnyRole('RESIDENT','USER','OWNER','TENANT','ADMIN','COMMUNITY_ADMIN','COMMUNITY_MGMT_ADMIN','SUPER_ADMIN')")
    public ResponseEntity<List<MoveRequest>> my(@AuthenticationPrincipal UserPrincipal principal) {
        UserPrincipal caller = OpsTenantSupport.requirePrincipal(principal);
        return ResponseEntity.ok(service.getForResident(caller.getUserId()));
    }

    @PutMapping("/{id}/approve")
    @PreAuthorize("hasAnyRole('ADMIN','COMMUNITY_ADMIN','COMMUNITY_MGMT_ADMIN','SUPER_ADMIN','OPS_MANAGER','FACILITY_MANAGER')")
    public ResponseEntity<MoveRequest> approve(@PathVariable Long id,
            @RequestBody ReviewRequest req,
            @AuthenticationPrincipal UserPrincipal principal) {
        UserPrincipal caller = OpsTenantSupport.requirePrincipal(principal);
        Long communityScope = OpsTenantSupport.isSuperAdmin(caller) ? null : OpsTenantSupport.resolveCommunityId(caller, null);
        return ResponseEntity.ok(service.approve(id, caller.getUserId(), communityScope, req.notes()));
    }

    @PutMapping("/{id}/reject")
    @PreAuthorize("hasAnyRole('ADMIN','COMMUNITY_ADMIN','COMMUNITY_MGMT_ADMIN','SUPER_ADMIN','OPS_MANAGER','FACILITY_MANAGER')")
    public ResponseEntity<MoveRequest> reject(@PathVariable Long id,
            @RequestBody ReviewRequest req,
            @AuthenticationPrincipal UserPrincipal principal) {
        UserPrincipal caller = OpsTenantSupport.requirePrincipal(principal);
        Long communityScope = OpsTenantSupport.isSuperAdmin(caller) ? null : OpsTenantSupport.resolveCommunityId(caller, null);
        return ResponseEntity.ok(service.reject(id, caller.getUserId(), communityScope, req.notes()));
    }

    @PutMapping("/{id}/checklist/{itemId}")
    @PreAuthorize("hasAnyRole('RESIDENT','USER','OWNER','TENANT','ADMIN','COMMUNITY_ADMIN','COMMUNITY_MGMT_ADMIN','SUPER_ADMIN','OPS_MANAGER','FACILITY_MANAGER')")
    public ResponseEntity<MoveChecklistCompletion> updateChecklist(
            @PathVariable Long id,
            @PathVariable Long itemId,
            @RequestBody ChecklistUpdateRequest req,
            @AuthenticationPrincipal UserPrincipal principal) {
        UserPrincipal caller = OpsTenantSupport.requirePrincipal(principal);
        Long communityScope = OpsTenantSupport.isSuperAdmin(caller) ? null : OpsTenantSupport.resolveCommunityId(caller, null);
        boolean isAdmin = OpsTenantSupport.hasAnyRole(caller,
                "ADMIN", "COMMUNITY_ADMIN", "COMMUNITY_MGMT_ADMIN", "SUPER_ADMIN", "OPS_MANAGER", "FACILITY_MANAGER");
        return ResponseEntity.ok(service.updateChecklist(id, itemId, req.completed(), caller.getUserId(), communityScope, isAdmin, req.notes()));
    }

    @GetMapping("/{id}/checklist")
    @PreAuthorize("hasAnyRole('RESIDENT','USER','OWNER','TENANT','ADMIN','COMMUNITY_ADMIN','COMMUNITY_MGMT_ADMIN','SUPER_ADMIN','OPS_MANAGER','FACILITY_MANAGER')")
    public ResponseEntity<List<MoveChecklistCompletion>> getChecklist(
            @PathVariable Long id,
            @AuthenticationPrincipal UserPrincipal principal) {
        UserPrincipal caller = OpsTenantSupport.requirePrincipal(principal);
        Long communityScope = OpsTenantSupport.isSuperAdmin(caller) ? null : OpsTenantSupport.resolveCommunityId(caller, null);
        boolean isAdmin = OpsTenantSupport.hasAnyRole(caller,
                "ADMIN", "COMMUNITY_ADMIN", "COMMUNITY_MGMT_ADMIN", "SUPER_ADMIN", "OPS_MANAGER", "FACILITY_MANAGER");
        return ResponseEntity.ok(service.getChecklist(id, caller.getUserId(), communityScope, isAdmin));
    }

    @PostMapping("/{id}/noc")
    @PreAuthorize("hasAnyRole('ADMIN','COMMUNITY_ADMIN','COMMUNITY_MGMT_ADMIN','SUPER_ADMIN','OPS_MANAGER','FACILITY_MANAGER')")
    public ResponseEntity<MoveRequest> issueNoc(@PathVariable Long id,
            @AuthenticationPrincipal UserPrincipal principal) {
        UserPrincipal caller = OpsTenantSupport.requirePrincipal(principal);
        Long communityScope = OpsTenantSupport.isSuperAdmin(caller) ? null : OpsTenantSupport.resolveCommunityId(caller, null);
        return ResponseEntity.ok(service.issueNoc(id, caller.getUserId(), communityScope));
    }

    record ReviewRequest(String notes) {}
    record ChecklistUpdateRequest(boolean completed, String notes) {}
}
