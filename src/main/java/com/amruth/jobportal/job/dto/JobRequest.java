package com.amruth.jobportal.job.dto;

import com.amruth.jobportal.job.entity.EmploymentType;
import com.amruth.jobportal.job.entity.JobStatus;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.Set;

public record JobRequest(
        @NotBlank @Size(max = 180) String title,
        @NotBlank @Size(max = 12000) String description,
        @NotBlank @Size(max = 160) String location,
        @NotNull EmploymentType employmentType,
        @NotNull JobStatus status,
        @DecimalMin("0.00") BigDecimal salaryMin,
        @DecimalMin("0.00") BigDecimal salaryMax,
        @Size(max = 30) Set<@NotBlank @Size(max = 80) String> skills
) {}
