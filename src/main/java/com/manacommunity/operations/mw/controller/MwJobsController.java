package com.manacommunity.operations.mw.controller;

import com.manacommunity.operations.service.HrEmployeeService;
import com.manacommunity.operations.mw.dto.*;
import com.manacommunity.operations.mw.service.MwJobsService;
import com.manacommunity.common.user.model.AppUser;
import com.manacommunity.common.user.security.UserPrincipal;
import com.manacommunity.operations.service.LoggedInUserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/mw/jobs")
@RequiredArgsConstructor
@PreAuthorize("isAuthenticated()")
public class MwJobsController {

    private final MwJobsService jobsService;
    private final LoggedInUserService loggedInUserService;
    private final HrEmployeeService employeeService;

    // ── Community job board (public) ─────────────────────────────────────────

    @GetMapping
    @PreAuthorize("permitAll()")
    public ResponseEntity<?> getCommunityJobs(@RequestParam(required = false) String search) {
        return ResponseEntity.ok(jobsService.getCommunityJobs(search).stream()
                .map(MwJobListingPublicResponse::from)
                .toList());
    }

    // ── Employer: manage org listings ────────────────────────────────────────

    @GetMapping("/orgs/{orgId}/listings")
    public ResponseEntity<?> getOrgListings(
            @PathVariable Long orgId,
            @AuthenticationPrincipal UserPrincipal principal) {
        AppUser user = loggedInUserService.resolve(principal);
        employeeService.resolveAndVerifyMembership(orgId, user.getId());
        return ResponseEntity.ok(jobsService.getOrgListings(orgId));
    }

    @PostMapping("/orgs/{orgId}/listings")
    public ResponseEntity<?> createListing(
            @PathVariable Long orgId,
            @Valid @RequestBody CreateJobListingRequest req,
            @AuthenticationPrincipal UserPrincipal principal) {
        AppUser user = loggedInUserService.resolve(principal);
        employeeService.verifyManagerAccess(orgId, user.getId());
        return ResponseEntity.ok(jobsService.createJobListing(orgId, user.getId(), req));
    }

    @PatchMapping("/orgs/{orgId}/listings/{jobId}/pause")
    public ResponseEntity<?> pauseListing(
            @PathVariable Long orgId,
            @PathVariable Long jobId,
            @AuthenticationPrincipal UserPrincipal principal) {
        AppUser user = loggedInUserService.resolve(principal);
        employeeService.verifyManagerAccess(orgId, user.getId());
        return ResponseEntity.ok(jobsService.pauseListing(orgId, jobId));
    }

    @PatchMapping("/orgs/{orgId}/listings/{jobId}/close")
    public ResponseEntity<?> closeListing(
            @PathVariable Long orgId,
            @PathVariable Long jobId,
            @AuthenticationPrincipal UserPrincipal principal) {
        AppUser user = loggedInUserService.resolve(principal);
        employeeService.verifyManagerAccess(orgId, user.getId());
        return ResponseEntity.ok(jobsService.closeListing(orgId, jobId));
    }

    @GetMapping("/orgs/{orgId}/listings/{jobId}/applications")
    public ResponseEntity<?> getApplications(
            @PathVariable Long orgId,
            @PathVariable Long jobId,
            @AuthenticationPrincipal UserPrincipal principal) {
        AppUser user = loggedInUserService.resolve(principal);
        employeeService.resolveAndVerifyMembership(orgId, user.getId());
        return ResponseEntity.ok(jobsService.getJobApplications(orgId, jobId));
    }

    @PostMapping("/orgs/{orgId}/listings/{jobId}/applications/{appId}/respond")
    public ResponseEntity<?> respondToApplication(
            @PathVariable Long orgId,
            @PathVariable Long jobId,
            @PathVariable Long appId,
            @Valid @RequestBody JobApplicationResponseRequest req,
            @AuthenticationPrincipal UserPrincipal principal) {
        AppUser user = loggedInUserService.resolve(principal);
        employeeService.verifyManagerAccess(orgId, user.getId());
        return ResponseEntity.ok(jobsService.respondToApplication(orgId, jobId, appId, req));
    }

    // ── Worker: apply and track ───────────────────────────────────────────────

    @PostMapping("/listings/{jobId}/apply")
    public ResponseEntity<?> applyToJob(
            @PathVariable Long jobId,
            @RequestBody ApplyToJobRequest req,
            @AuthenticationPrincipal UserPrincipal principal) {
        AppUser user = loggedInUserService.resolve(principal);
        return ResponseEntity.ok(jobsService.applyToJob(jobId, user.getId(), req));
    }

    @GetMapping("/my-applications")
    public ResponseEntity<?> getMyApplications(@AuthenticationPrincipal UserPrincipal principal) {
        AppUser user = loggedInUserService.resolve(principal);
        return ResponseEntity.ok(jobsService.getMyApplications(user.getId()).stream()
                .map(MwMyApplicationResponse::from)
                .toList());
    }
}
