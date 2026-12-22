package com.manacommunity.operations.communityops.attendance;

import com.manacommunity.common.user.security.UserPrincipal;
import com.manacommunity.operations.security.OpsTenantSupport;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/staff/attendance")
@RequiredArgsConstructor
public class StaffAttendanceController {

    private final StaffAttendanceService service;

    @PostMapping("/clock-in")
    @PreAuthorize("hasAnyRole('SECURITY_GUARD','GUARD','SECURITY_OFFICER','ADMIN','COMMUNITY_ADMIN','COMMUNITY_MGMT_ADMIN','SUPER_ADMIN','OPS_MANAGER','FACILITY_MANAGER','STAFF')")
    public ResponseEntity<StaffShift> clockIn(@RequestBody ClockRequest req,
            @AuthenticationPrincipal UserPrincipal principal) {
        UserPrincipal caller = OpsTenantSupport.requirePrincipal(principal);
        Long communityId = OpsTenantSupport.resolveCommunityId(caller, null);
        return ResponseEntity.ok(service.clockIn(communityId, req.staffUserId(), caller.getUserId()));
    }

    @PostMapping("/clock-out")
    @PreAuthorize("hasAnyRole('SECURITY_GUARD','GUARD','SECURITY_OFFICER','ADMIN','COMMUNITY_ADMIN','COMMUNITY_MGMT_ADMIN','SUPER_ADMIN','OPS_MANAGER','FACILITY_MANAGER','STAFF')")
    public ResponseEntity<StaffShift> clockOut(@RequestBody ClockRequest req,
            @AuthenticationPrincipal UserPrincipal principal) {
        Long communityId = OpsTenantSupport.resolveCommunityId(principal, null);
        return ResponseEntity.ok(service.clockOut(communityId, req.staffUserId()));
    }

    @PostMapping("/mark")
    @PreAuthorize("hasAnyRole('ADMIN','COMMUNITY_ADMIN','COMMUNITY_MGMT_ADMIN','SUPER_ADMIN','OPS_MANAGER','FACILITY_MANAGER','SECURITY_OFFICER')")
    public ResponseEntity<StaffShift> mark(@RequestBody MarkAttendanceRequest req,
            @AuthenticationPrincipal UserPrincipal principal) {
        UserPrincipal caller = OpsTenantSupport.requirePrincipal(principal);
        Long communityId = OpsTenantSupport.resolveCommunityId(caller, null);
        return ResponseEntity.ok(service.markAttendance(communityId,
            req.staffUserId(), req.status(), caller.getUserId(), req.notes()));
    }

    @GetMapping("/report")
    @PreAuthorize("hasAnyRole('ADMIN','COMMUNITY_ADMIN','COMMUNITY_MGMT_ADMIN','SUPER_ADMIN','OPS_MANAGER','FACILITY_MANAGER','SECURITY_OFFICER')")
    public ResponseEntity<List<StaffShift>> report(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @AuthenticationPrincipal UserPrincipal principal) {
        Long communityId = OpsTenantSupport.resolveCommunityId(principal, null);
        return ResponseEntity.ok(service.getReport(communityId, from, to));
    }

    @GetMapping("/summary")
    @PreAuthorize("hasAnyRole('ADMIN','COMMUNITY_ADMIN','COMMUNITY_MGMT_ADMIN','SUPER_ADMIN','OPS_MANAGER','FACILITY_MANAGER','SECURITY_OFFICER')")
    public ResponseEntity<Map<AttendanceStatus, Long>> summary(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @AuthenticationPrincipal UserPrincipal principal) {
        Long communityId = OpsTenantSupport.resolveCommunityId(principal, null);
        return ResponseEntity.ok(service.getSummary(communityId, from, to));
    }

    @PostMapping("/leave")
    @PreAuthorize("hasAnyRole('STAFF','SECURITY_GUARD','GUARD','SECURITY_OFFICER','ADMIN','COMMUNITY_ADMIN','COMMUNITY_MGMT_ADMIN','SUPER_ADMIN','OPS_MANAGER','FACILITY_MANAGER')")
    public ResponseEntity<StaffLeaveRequest> applyLeave(@RequestBody LeaveRequest req,
            @AuthenticationPrincipal UserPrincipal principal) {
        UserPrincipal caller = OpsTenantSupport.requirePrincipal(principal);
        Long communityId = OpsTenantSupport.resolveCommunityId(caller, null);
        boolean isManager = OpsTenantSupport.hasAnyRole(caller,
                "ADMIN", "COMMUNITY_ADMIN", "COMMUNITY_MGMT_ADMIN", "SUPER_ADMIN", "OPS_MANAGER", "FACILITY_MANAGER");
        Long staffUserId = isManager && req.staffUserId() != null ? req.staffUserId() : caller.getUserId();
        return ResponseEntity.status(201).body(service.createLeaveRequest(communityId,
            staffUserId, req.leaveType(), req.fromDate(), req.toDate(), req.reason()));
    }

    @PutMapping("/leave/{id}/review")
    @PreAuthorize("hasAnyRole('ADMIN','COMMUNITY_ADMIN','COMMUNITY_MGMT_ADMIN','SUPER_ADMIN','OPS_MANAGER','FACILITY_MANAGER')")
    public ResponseEntity<StaffLeaveRequest> reviewLeave(@PathVariable Long id,
            @RequestBody LeaveReviewRequest req,
            @AuthenticationPrincipal UserPrincipal principal) {
        UserPrincipal caller = OpsTenantSupport.requirePrincipal(principal);
        Long communityScope = OpsTenantSupport.isSuperAdmin(caller) ? null : OpsTenantSupport.resolveCommunityId(caller, null);
        return ResponseEntity.ok(service.reviewLeave(id, caller.getUserId(), communityScope, req.approved(), req.notes()));
    }

    @GetMapping("/leave/pending")
    @PreAuthorize("hasAnyRole('ADMIN','COMMUNITY_ADMIN','COMMUNITY_MGMT_ADMIN','SUPER_ADMIN','OPS_MANAGER','FACILITY_MANAGER')")
    public ResponseEntity<List<StaffLeaveRequest>> pendingLeaves(@AuthenticationPrincipal UserPrincipal principal) {
        Long communityId = OpsTenantSupport.resolveCommunityId(principal, null);
        return ResponseEntity.ok(service.getPendingLeaves(communityId));
    }

    record ClockRequest(Long staffUserId) {}
    record MarkAttendanceRequest(Long staffUserId, AttendanceStatus status, String notes) {}
    record LeaveRequest(Long staffUserId, LeaveType leaveType, LocalDate fromDate, LocalDate toDate, String reason) {}
    record LeaveReviewRequest(boolean approved, String notes) {}
}
