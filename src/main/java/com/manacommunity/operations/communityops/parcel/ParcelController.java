package com.manacommunity.operations.communityops.parcel;

import com.manacommunity.common.user.security.UserPrincipal;
import com.manacommunity.operations.security.OpsTenantSupport;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/parcels")
@RequiredArgsConstructor
public class ParcelController {

    private final ParcelService service;

    @PostMapping("/receive")
    @PreAuthorize("hasAnyRole('SECURITY_GUARD','GUARD','SECURITY_OFFICER','ADMIN','COMMUNITY_ADMIN','COMMUNITY_MGMT_ADMIN','SUPER_ADMIN','OPS_MANAGER','FACILITY_MANAGER')")
    public ResponseEntity<ParcelLog> receive(@RequestBody ParcelReceiveRequest req,
            @AuthenticationPrincipal UserPrincipal principal) {
        UserPrincipal caller = OpsTenantSupport.requirePrincipal(principal);
        Long communityId = OpsTenantSupport.resolveCommunityId(caller, null);
        return ResponseEntity.status(201).body(service.receive(communityId, caller.getUserId(), req));
    }

    @GetMapping("/pending")
    @PreAuthorize("hasAnyRole('SECURITY_GUARD','GUARD','SECURITY_OFFICER','ADMIN','COMMUNITY_ADMIN','COMMUNITY_MGMT_ADMIN','SUPER_ADMIN','OPS_MANAGER','FACILITY_MANAGER')")
    public ResponseEntity<List<ParcelLog>> pending(
            @RequestParam(required = false) Long communityId,
            @AuthenticationPrincipal UserPrincipal principal) {
        Long resolvedCommunityId = OpsTenantSupport.resolveCommunityId(principal, communityId);
        return ResponseEntity.ok(service.getPendingForCommunity(resolvedCommunityId));
    }

    @GetMapping("/my")
    @PreAuthorize("hasAnyRole('RESIDENT','USER','OWNER','TENANT','ADMIN','COMMUNITY_ADMIN','COMMUNITY_MGMT_ADMIN','SUPER_ADMIN')")
    public ResponseEntity<List<ParcelLog>> myParcels(@AuthenticationPrincipal UserPrincipal principal) {
        UserPrincipal caller = OpsTenantSupport.requirePrincipal(principal);
        return ResponseEntity.ok(service.getMyParcels(caller.getUserId()));
    }

    @PostMapping("/{id}/acknowledge")
    @PreAuthorize("hasAnyRole('RESIDENT','USER','OWNER','TENANT','SECURITY_GUARD','GUARD','ADMIN','COMMUNITY_ADMIN','COMMUNITY_MGMT_ADMIN','SUPER_ADMIN')")
    public ResponseEntity<ParcelLog> acknowledge(@PathVariable Long id,
            @RequestBody AcknowledgeRequest req,
            @AuthenticationPrincipal UserPrincipal principal) {
        UserPrincipal caller = OpsTenantSupport.requirePrincipal(principal);
        Long communityScope = OpsTenantSupport.isSuperAdmin(caller) ? null : OpsTenantSupport.resolveCommunityId(caller, null);
        boolean allowOverride = OpsTenantSupport.hasAnyRole(caller,
                "ADMIN", "COMMUNITY_ADMIN", "COMMUNITY_MGMT_ADMIN", "SUPER_ADMIN", "SECURITY_GUARD", "GUARD", "OPS_MANAGER");
        return ResponseEntity.ok(service.acknowledge(id, caller.getUserId(), communityScope, allowOverride, req.otp()));
    }

    record AcknowledgeRequest(String otp) {}
}
