package com.amruth.jobportal.config;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@ConfigurationProperties(prefix = "app.upload")
@Validated
public record UploadProperties(@NotBlank String dir, @Positive int maxSizeMb) {}
