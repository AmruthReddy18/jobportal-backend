package com.amruth.jobportal.job.dto;

import com.amruth.jobportal.job.entity.EmploymentType;
import com.amruth.jobportal.job.entity.JobStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Set;

public record JobResponse(Long id, String title, String description, String location,
                          EmploymentType employmentType, JobStatus status, BigDecimal salaryMin,
                          BigDecimal salaryMax, Long companyId, String companyName,
                          Long recruiterId, Set<String> skills, Instant createdAt) {}
