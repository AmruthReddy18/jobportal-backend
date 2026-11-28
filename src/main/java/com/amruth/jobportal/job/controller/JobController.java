package com.amruth.jobportal.job.controller;

import com.amruth.jobportal.common.response.APIresponse;
import com.amruth.jobportal.job.dto.JobRequest;
import com.amruth.jobportal.job.dto.JobResponse;
import com.amruth.jobportal.job.entity.EmploymentType;
import com.amruth.jobportal.job.service.JobService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

@RestController @RequestMapping("/api/jobs") @RequiredArgsConstructor
public class JobController {
    private final JobService jobService;

    @GetMapping
    public APIresponse<Page<JobResponse>> search(@RequestParam(required = false) String title,
            @RequestParam(required = false) String location, @RequestParam(required = false) EmploymentType type,
            @RequestParam(required = false) String skill,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return APIresponse.success(jobService.search(title, location, type, skill, pageable));
    }
    @GetMapping("/{id}")
    public APIresponse<JobResponse> get(@PathVariable Long id) { return APIresponse.success(jobService.get(id)); }
    @GetMapping("/mine") @PreAuthorize("hasRole('RECRUITER')")
    @SecurityRequirement(name = "bearerAuth")
    public APIresponse<Page<JobResponse>> mine(@AuthenticationPrincipal UserDetails user, @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return APIresponse.success(jobService.mine(user.getUsername(), pageable));
    }
    @PostMapping @PreAuthorize("hasRole('RECRUITER')")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<APIresponse<JobResponse>> create(@AuthenticationPrincipal UserDetails user, @Valid @RequestBody JobRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(APIresponse.success("Job created", jobService.create(user.getUsername(), request)));
    }
    @PutMapping("/{id}") @PreAuthorize("hasRole('RECRUITER')")
    @SecurityRequirement(name = "bearerAuth")
    public APIresponse<JobResponse> update(@AuthenticationPrincipal UserDetails user, @PathVariable Long id, @Valid @RequestBody JobRequest request) {
        return APIresponse.success("Job updated", jobService.update(user.getUsername(), id, request));
    }
    @DeleteMapping("/{id}") @PreAuthorize("hasRole('RECRUITER')")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<Void> delete(@AuthenticationPrincipal UserDetails user, @PathVariable Long id) {
        jobService.delete(user.getUsername(), id); return ResponseEntity.noContent().build();
    }
}
