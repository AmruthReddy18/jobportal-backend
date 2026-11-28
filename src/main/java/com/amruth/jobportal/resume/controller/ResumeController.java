package com.amruth.jobportal.resume.controller;

import com.amruth.jobportal.common.response.APIresponse;
import com.amruth.jobportal.resume.dto.ResumeResponse;
import com.amruth.jobportal.resume.service.ResumeService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

import java.nio.charset.StandardCharsets;
import java.util.List;

@RestController @RequestMapping("/api/resumes") @RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
public class ResumeController {
    private final ResumeService resumeService;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE) @PreAuthorize("hasRole('JOB_SEEKER')")
    public ResponseEntity<APIresponse<ResumeResponse>> upload(@AuthenticationPrincipal UserDetails user,
            @RequestPart("file") MultipartFile file) throws java.io.IOException {
        return ResponseEntity.status(201).body(APIresponse.success("Resume uploaded", resumeService.upload(user.getUsername(), file)));
    }
    @GetMapping @PreAuthorize("hasRole('JOB_SEEKER')")
    public APIresponse<List<ResumeResponse>> list(@AuthenticationPrincipal UserDetails user) { return APIresponse.success(resumeService.list(user.getUsername())); }
    @GetMapping("/{id}/download")
    public ResponseEntity<Resource> download(@AuthenticationPrincipal UserDetails user, @PathVariable Long id) {
        ResumeService.Download download = resumeService.download(user.getUsername(), id);
        return ResponseEntity.ok().contentType(MediaType.parseMediaType(download.contentType()))
                .contentLength(download.size())
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment()
                        .filename(download.filename(), StandardCharsets.UTF_8).build().toString())
                .body(download.resource());
    }
    @DeleteMapping("/{id}") @PreAuthorize("hasRole('JOB_SEEKER')")
    public ResponseEntity<Void> delete(@AuthenticationPrincipal UserDetails user, @PathVariable Long id) {
        resumeService.delete(user.getUsername(), id); return ResponseEntity.noContent().build();
    }
}
