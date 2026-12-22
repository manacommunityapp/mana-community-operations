package com.manacommunity.operations.communityops.pass;

import com.manacommunity.common.user.security.UserPrincipal;
import com.manacommunity.operations.security.OpsTenantSupport;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/digital-pass")
@RequiredArgsConstructor
public class DigitalPassController {

    private final DigitalPassService service;

    @PostMapping
    @PreAuthorize("hasAnyRole('RESIDENT','USER','OWNER','TENANT','ADMIN','COMMUNITY_ADMIN','COMMUNITY_MGMT_ADMIN','SUPER_ADMIN')")
    public ResponseEntity<DigitalPass> generate(@RequestBody DigitalPassRequest req,
            @AuthenticationPrincipal UserPrincipal principal) {
        UserPrincipal caller = OpsTenantSupport.requirePrincipal(principal);
        Long communityId = OpsTenantSupport.resolveCommunityId(caller, null);
        return ResponseEntity.status(201).body(service.generate(communityId, caller.getUserId(), req));
    }

    @GetMapping("/my")
    @PreAuthorize("hasAnyRole('RESIDENT','USER','OWNER','TENANT','ADMIN','COMMUNITY_ADMIN','COMMUNITY_MGMT_ADMIN','SUPER_ADMIN')")
    public ResponseEntity<List<DigitalPass>> myPasses(@AuthenticationPrincipal UserPrincipal principal) {
        UserPrincipal caller = OpsTenantSupport.requirePrincipal(principal);
        return ResponseEntity.ok(service.getMyActivePasses(caller.getUserId()));
    }

    @GetMapping("/flat/{flatNumber}")
    @PreAuthorize("hasAnyRole('SECURITY_GUARD','GUARD','SECURITY_OFFICER','ADMIN','COMMUNITY_ADMIN','COMMUNITY_MGMT_ADMIN','SUPER_ADMIN','OPS_MANAGER','FACILITY_MANAGER')")
    public ResponseEntity<List<DigitalPass>> forFlat(@PathVariable String flatNumber,
            @AuthenticationPrincipal UserPrincipal principal) {
        Long communityId = OpsTenantSupport.resolveCommunityId(principal, null);
        return ResponseEntity.ok(service.getActivePassesForFlat(communityId, flatNumber));
    }

    @PostMapping("/scan")
    @PreAuthorize("hasAnyRole('SECURITY_GUARD','GUARD','SECURITY_OFFICER','ADMIN','COMMUNITY_ADMIN','COMMUNITY_MGMT_ADMIN','SUPER_ADMIN','OPS_MANAGER','FACILITY_MANAGER')")
    public ResponseEntity<DigitalPass> scan(@RequestBody ScanRequest req,
            @AuthenticationPrincipal UserPrincipal principal) {
        UserPrincipal caller = OpsTenantSupport.requirePrincipal(principal);
        Long communityScope = OpsTenantSupport.isSuperAdmin(caller) ? null : OpsTenantSupport.resolveCommunityId(caller, null);
        return ResponseEntity.ok(service.scan(req.token(), caller.getUserId(), communityScope));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('RESIDENT','USER','OWNER','TENANT','ADMIN','COMMUNITY_ADMIN','COMMUNITY_MGMT_ADMIN','SUPER_ADMIN')")
    public ResponseEntity<Void> revoke(@PathVariable Long id,
            @AuthenticationPrincipal UserPrincipal principal) {
        UserPrincipal caller = OpsTenantSupport.requirePrincipal(principal);
        Long communityScope = OpsTenantSupport.isSuperAdmin(caller) ? null : OpsTenantSupport.resolveCommunityId(caller, null);
        boolean allowOverride = OpsTenantSupport.hasAnyRole(caller,
                "ADMIN", "COMMUNITY_ADMIN", "COMMUNITY_MGMT_ADMIN", "SUPER_ADMIN");
        service.revoke(id, caller.getUserId(), communityScope, allowOverride);
        return ResponseEntity.noContent().build();
    }

    record ScanRequest(String token) {}
}
