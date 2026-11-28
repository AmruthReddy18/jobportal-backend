package com.amruth.jobportal.application.dto;

import com.amruth.jobportal.application.entity.ApplicationStatus;
import jakarta.validation.constraints.NotNull;

public record StatusUpdateRequest(@NotNull ApplicationStatus status) {}
