package com.amruth.jobportal.company.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CompanyRequest(
        @NotBlank @Size(max = 160) String name,
        @Size(max = 5000) String description,
        @Pattern(regexp = "^$|^https?://.+", message = "Website must start with http:// or https://") @Size(max = 255) String website,
        @Size(max = 160) String location
) {}
