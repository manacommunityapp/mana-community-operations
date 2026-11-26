package com.manacommunity.operations.communityops.dashboard;

import com.manacommunity.operations.client.repository.CommunityRepository;
import com.manacommunity.common.user.security.UserPrincipal;
import com.manacommunity.common.user.model.AppUser;
import com.manacommunity.operations.service.LoggedInUserService;
import com.manacommunity.operations.service.PermissionCheckService;
import com.manacommunity.common.dto.ApiResponse;
import com.manacommunity.operations.websocket.WebSocketSessionTracker;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.messaging.simp.user.SimpSubscription;
import org.springframework.messaging.simp.user.SimpUserRegistry;
import org.springframework.scheduling.annotation.Scheduled;

import java.util.HashSet;
import java.util.Set;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.AccessDeniedException;

import static com.manacommunity.operations.constant.PermissionConstants.ROLE_SUPER_ADMIN;
import static com.manacommunity.operations.constant.PermissionConstants.VIEW_ADMIN_DASHBOARD;

@Tag(name = "Community Ops Dashboard")
@RestController
@RequestMapping({"/api/community/ops", "/api/community/{communityId}/ops"})
@RequiredArgsConstructor
@Slf4j
public class CommunityOpsDashboardController {

    private final CommunityOpsDashboardService dashboardService;
    private final SimpMessagingTemplate messagingTemplate;
    private final CommunityRepository communityRepository;
    private final LoggedInUserService loggedInUserService;
    private final PermissionCheckService permissionCheckService;

    @Autowired(required = false)
    private WebSocketSessionTracker sessionTracker;

    @Autowired(required = false)
    private SimpUserRegistry simpUserRegistry;

    @GetMapping("/snapshot")
    public ResponseEntity<ApiResponse<CommunityOpsSnapshot>> getSnapshot(
            @PathVariable(name = "communityId", required = false) Long pathCommunityId,
            @RequestParam(required = false) Long communityId,
            @AuthenticationPrincipal UserPrincipal principal) {
        Long targetCommunityId = pathCommunityId != null ? pathCommunityId : communityId;
        if (targetCommunityId == null) {
            throw new IllegalArgumentException("communityId is required");
        }
        permissionCheckService.requireAnyPermission(principal, VIEW_ADMIN_DASHBOARD);
        AppUser caller = loggedInUserService.resolve(principal);
        Long callerCommunityId = caller.getCommunity() != null ? caller.getCommunity().getId() : null;
        if (!caller.hasRole(ROLE_SUPER_ADMIN) && !targetCommunityId.equals(callerCommunityId)) {
            throw new AccessDeniedException("You may only view the operations snapshot for your community");
        }
        return ResponseEntity.ok(ApiResponse.ok(dashboardService.buildSnapshot(targetCommunityId)));
    }

    @Scheduled(fixedRate = 30_000)
    public void pushSnapshotsToAll() {
        Set<Long> subscribedCommunities = null;
        if (simpUserRegistry != null) {
            subscribedCommunities = findSubscribedCommunityIds();
            if (subscribedCommunities.isEmpty()) {
                log.trace("Skipping Ops snapshot push: 0 active /topic/community/*/ops subscribers");
                return;
            }
        } else if (sessionTracker != null && !sessionTracker.hasActiveSessions()) {
            log.trace("Skipping Ops snapshot push: 0 active WebSocket sessions");
            return;
        }

        final Set<Long> targetIds = subscribedCommunities;
        communityRepository.findByActiveTrueOrderByNameAsc().forEach(community -> {
            if (targetIds != null && !targetIds.contains(community.getId())) {
                return;
            }
            try {
                CommunityOpsSnapshot snapshot = dashboardService.buildSnapshot(community.getId());
                messagingTemplate.convertAndSend(
                        "/topic/community/" + community.getId() + "/ops", snapshot);
            } catch (Exception e) {
                log.warn("Ops snapshot push failed for community {}: {}", community.getId(), e.getMessage());
            }
        });
    }

    private Set<Long> findSubscribedCommunityIds() {
        Set<Long> ids = new HashSet<>();
        for (SimpSubscription sub : simpUserRegistry.findSubscriptions(s -> {
            String dest = s.getDestination();
            return dest != null && dest.startsWith("/topic/community/") && dest.endsWith("/ops");
        })) {
            String dest = sub.getDestination();
            String mid = dest.substring("/topic/community/".length(), dest.length() - "/ops".length());
            try {
                ids.add(Long.parseLong(mid));
            } catch (NumberFormatException ignored) {
            }
        }
        return ids;
    }
}
