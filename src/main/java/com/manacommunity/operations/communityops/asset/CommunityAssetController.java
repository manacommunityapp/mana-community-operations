package com.manacommunity.operations.communityops.asset;

import com.manacommunity.common.user.security.UserPrincipal;
import com.manacommunity.operations.security.OpsTenantSupport;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/assets")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMIN','COMMUNITY_ADMIN','COMMUNITY_MGMT_ADMIN','SUPER_ADMIN','OPS_MANAGER','FACILITY_MANAGER','STAFF')")
public class CommunityAssetController {

    private final AssetMaintenanceService service;

    @PostMapping
    public ResponseEntity<CommunityAsset> create(@RequestBody AssetDto req,
            @AuthenticationPrincipal UserPrincipal principal) {
        Long communityId = OpsTenantSupport.resolveCommunityId(principal, null);
        return ResponseEntity.status(201).body(service.createAsset(communityId, req));
    }

    @GetMapping
    public ResponseEntity<List<CommunityAsset>> list(
            @RequestParam(required = false) AssetCategory category,
            @RequestParam(required = false) AssetStatus status,
            @AuthenticationPrincipal UserPrincipal principal) {
        Long communityId = OpsTenantSupport.resolveCommunityId(principal, null);
        return ResponseEntity.ok(service.getAssets(communityId, category, status));
    }

    @PutMapping("/{id}")
    public ResponseEntity<CommunityAsset> update(@PathVariable Long id, @RequestBody AssetDto req,
            @AuthenticationPrincipal UserPrincipal principal) {
        UserPrincipal caller = OpsTenantSupport.requirePrincipal(principal);
        Long communityScope = OpsTenantSupport.isSuperAdmin(caller) ? null : OpsTenantSupport.resolveCommunityId(caller, null);
        return ResponseEntity.ok(service.updateAsset(id, communityScope, req));
    }

    @PostMapping("/{id}/maintenance")
    public ResponseEntity<AssetMaintenanceLog> logMaintenance(@PathVariable Long id,
            @RequestBody MaintenanceLogDto req,
            @AuthenticationPrincipal UserPrincipal principal) {
        UserPrincipal caller = OpsTenantSupport.requirePrincipal(principal);
        Long communityScope = OpsTenantSupport.isSuperAdmin(caller) ? null : OpsTenantSupport.resolveCommunityId(caller, null);
        return ResponseEntity.status(201).body(service.logMaintenance(id, req, caller.getUserId(), communityScope));
    }

    @GetMapping("/{id}/maintenance")
    public ResponseEntity<List<AssetMaintenanceLog>> history(
            @PathVariable Long id,
            @AuthenticationPrincipal UserPrincipal principal) {
        UserPrincipal caller = OpsTenantSupport.requirePrincipal(principal);
        Long communityScope = OpsTenantSupport.isSuperAdmin(caller) ? null : OpsTenantSupport.resolveCommunityId(caller, null);
        return ResponseEntity.ok(service.getHistory(id, communityScope));
    }

    @GetMapping("/overdue")
    public ResponseEntity<List<AssetMaintenanceSchedule>> overdue(@AuthenticationPrincipal UserPrincipal principal) {
        Long communityId = OpsTenantSupport.resolveCommunityId(principal, null);
        return ResponseEntity.ok(service.getOverdue(communityId));
    }

    @GetMapping("/upcoming")
    public ResponseEntity<List<AssetMaintenanceSchedule>> upcoming(
            @RequestParam(defaultValue = "7") int days,
            @AuthenticationPrincipal UserPrincipal principal) {
        Long communityId = OpsTenantSupport.resolveCommunityId(principal, null);
        return ResponseEntity.ok(service.getUpcoming(communityId, days));
    }
}
