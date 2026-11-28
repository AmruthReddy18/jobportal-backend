package com.amruth.jobportal.resume.dto;

import java.time.Instant;

public record ResumeResponse(Long id, String originalFilename, String contentType,
                             long sizeBytes, Instant uploadedAt) {}
