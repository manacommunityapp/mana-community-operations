package com.manacommunity.operations.communityops.controlroom;

import com.manacommunity.common.user.security.UserPrincipal;
import com.manacommunity.operations.security.OpsTenantSupport;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ops")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','COMMUNITY_ADMIN','COMMUNITY_MGMT_ADMIN','OPS_MANAGER','FACILITY_MANAGER','SECURITY_OFFICER')")
public class OpsControlRoomController {

    private final OpsControlRoomService controlRoomService;
    private final RwaReportService reportService;

    @GetMapping("/control-room/summary")
    public ResponseEntity<OpsControlRoomSummary> summary(
            @RequestParam(required = false) Long communityId,
            @AuthenticationPrincipal UserPrincipal principal) {
        Long resolvedCommunityId = OpsTenantSupport.resolveCommunityId(principal, communityId);
        return ResponseEntity.ok(controlRoomService.getSummary(resolvedCommunityId));
    }

    @GetMapping("/reports/monthly")
    public ResponseEntity<RwaMonthlyReport> monthlyReport(
            @RequestParam(required = false) Long communityId,
            @RequestParam int year,
            @RequestParam int month,
            @AuthenticationPrincipal UserPrincipal principal) {
        Long resolvedCommunityId = OpsTenantSupport.resolveCommunityId(principal, communityId);
        return ResponseEntity.ok(reportService.generateMonthlyReport(resolvedCommunityId, year, month));
    }
}
