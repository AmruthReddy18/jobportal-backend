package com.amruth.jobportal.application.controller;

import com.amruth.jobportal.application.dto.ApplicationResponse;
import com.amruth.jobportal.application.dto.ApplyRequest;
import com.amruth.jobportal.application.dto.StatusUpdateRequest;
import com.amruth.jobportal.application.service.ApplicationService;
import com.amruth.jobportal.common.response.APIresponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

@RestController @RequestMapping("/api") @RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
public class ApplicationController {
    private final ApplicationService applicationService;

    @PostMapping("/jobs/{jobId}/applications") @PreAuthorize("hasRole('JOB_SEEKER')")
    public ResponseEntity<APIresponse<ApplicationResponse>> apply(@AuthenticationPrincipal UserDetails user,
            @PathVariable Long jobId, @Valid @RequestBody ApplyRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(APIresponse.success("Application submitted", applicationService.apply(user.getUsername(), jobId, request)));
    }
    @GetMapping("/applications/mine") @PreAuthorize("hasRole('JOB_SEEKER')")
    public APIresponse<Page<ApplicationResponse>> mine(@AuthenticationPrincipal UserDetails user,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return APIresponse.success(applicationService.mine(user.getUsername(), pageable));
    }
    @GetMapping("/jobs/{jobId}/applications") @PreAuthorize("hasRole('RECRUITER')")
    public APIresponse<Page<ApplicationResponse>> applicants(@AuthenticationPrincipal UserDetails user, @PathVariable Long jobId,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return APIresponse.success(applicationService.applicants(user.getUsername(), jobId, pageable));
    }
    @PatchMapping("/applications/{id}/status") @PreAuthorize("hasRole('RECRUITER')")
    public APIresponse<ApplicationResponse> status(@AuthenticationPrincipal UserDetails user, @PathVariable Long id,
            @Valid @RequestBody StatusUpdateRequest request) {
        return APIresponse.success("Application status updated", applicationService.updateStatus(user.getUsername(), id, request.status()));
    }
    @PatchMapping("/applications/{id}/withdraw") @PreAuthorize("hasRole('JOB_SEEKER')")
    public ResponseEntity<Void> withdraw(@AuthenticationPrincipal UserDetails user, @PathVariable Long id) {
        applicationService.withdraw(user.getUsername(), id); return ResponseEntity.noContent().build();
    }
}
