package com.amruth.jobportal.application.dto;

import com.amruth.jobportal.application.entity.ApplicationStatus;

import java.time.Instant;

public record ApplicationResponse(Long id, Long jobId, String jobTitle, Long applicantId,
                                  String applicantName, String applicantEmail, Long resumeId,
                                  ApplicationStatus status, String coverLetter, Instant createdAt) {}
