package com.manacommunity.operations.communityops.watchlist;

import com.manacommunity.common.user.security.UserPrincipal;
import com.manacommunity.operations.security.OpsTenantSupport;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/watchlist")
@RequiredArgsConstructor
public class WatchlistController {

    private final WatchlistService service;

    @PostMapping
    @PreAuthorize("hasAnyRole('SECURITY_GUARD','GUARD','SECURITY_OFFICER','ADMIN','COMMUNITY_ADMIN','COMMUNITY_MGMT_ADMIN','SUPER_ADMIN','OPS_MANAGER','FACILITY_MANAGER')")
    public ResponseEntity<WatchlistEntry> add(@RequestBody WatchlistEntryDto req,
            @AuthenticationPrincipal UserPrincipal principal) {
        UserPrincipal caller = OpsTenantSupport.requirePrincipal(principal);
        Long communityId = OpsTenantSupport.resolveCommunityId(caller, null);
        return ResponseEntity.status(201).body(service.add(communityId, caller.getUserId(), req));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('SECURITY_GUARD','GUARD','SECURITY_OFFICER','ADMIN','COMMUNITY_ADMIN','COMMUNITY_MGMT_ADMIN','SUPER_ADMIN','OPS_MANAGER','FACILITY_MANAGER')")
    public ResponseEntity<List<WatchlistEntry>> list(@AuthenticationPrincipal UserPrincipal principal) {
        Long communityId = OpsTenantSupport.resolveCommunityId(principal, null);
        return ResponseEntity.ok(service.getAll(communityId));
    }

    @PostMapping("/check")
    @PreAuthorize("hasAnyRole('SECURITY_GUARD','GUARD','SECURITY_OFFICER','ADMIN','COMMUNITY_ADMIN','COMMUNITY_MGMT_ADMIN','SUPER_ADMIN','OPS_MANAGER','FACILITY_MANAGER')")
    public ResponseEntity<List<WatchlistEntry>> check(@RequestBody CheckRequest req,
            @AuthenticationPrincipal UserPrincipal principal) {
        Long communityId = OpsTenantSupport.resolveCommunityId(principal, null);
        return ResponseEntity.ok(service.check(communityId, req.identifier()));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('SECURITY_OFFICER','ADMIN','COMMUNITY_ADMIN','COMMUNITY_MGMT_ADMIN','SUPER_ADMIN','OPS_MANAGER')")
    public ResponseEntity<Void> deactivate(@PathVariable Long id,
            @AuthenticationPrincipal UserPrincipal principal) {
        UserPrincipal caller = OpsTenantSupport.requirePrincipal(principal);
        Long communityScope = OpsTenantSupport.isSuperAdmin(caller) ? null : OpsTenantSupport.resolveCommunityId(caller, null);
        service.deactivate(id, caller.getUserId(), communityScope);
        return ResponseEntity.noContent().build();
    }

    record CheckRequest(String identifier) {}
}
