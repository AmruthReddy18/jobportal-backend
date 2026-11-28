package com.amruth.jobportal.application.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ApplyRequest(@NotNull Long resumeId, @Size(max = 5000) String coverLetter) {}
