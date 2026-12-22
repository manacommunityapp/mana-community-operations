package com.manacommunity.operations.communityops.manager;

import com.manacommunity.common.dto.ApiResponse;
import com.manacommunity.common.user.security.UserPrincipal;
import com.manacommunity.operations.security.OpsTenantSupport;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Community Manager Dashboard")
@RestController
@RequestMapping("/api/community/manager")
@PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','COMMUNITY_ADMIN','COMMUNITY_MGMT_ADMIN')")
@RequiredArgsConstructor
public class CommunityManagerController {

    private final CommunityManagerService managerService;

    @GetMapping("/snapshot")
    public ResponseEntity<ApiResponse<CommunityManagerSnapshot>> getSnapshot(
            @RequestParam(required = false) Long communityId,
            @AuthenticationPrincipal UserPrincipal principal) {
        Long resolvedCommunityId = OpsTenantSupport.resolveCommunityId(principal, communityId);
        return ResponseEntity.ok(ApiResponse.ok(managerService.getSnapshot(resolvedCommunityId)));
    }

    @PostMapping("/snapshot/refresh")
    public ResponseEntity<ApiResponse<CommunityManagerSnapshot>> refreshSnapshot(
            @RequestParam(required = false) Long communityId,
            @AuthenticationPrincipal UserPrincipal principal) {
        Long resolvedCommunityId = OpsTenantSupport.resolveCommunityId(principal, communityId);
        return ResponseEntity.ok(ApiResponse.ok(managerService.refreshSnapshot(resolvedCommunityId)));
    }
}
