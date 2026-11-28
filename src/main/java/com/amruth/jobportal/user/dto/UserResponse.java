package com.amruth.jobportal.user.dto;

import com.amruth.jobportal.user.entity.Role;

import java.time.Instant;

public record UserResponse(
        Long id,
        String fullName,
        String email,
        Role role,
        Instant createdAt
) {
}