package com.amruth.jobportal.auth.dto;

import com.amruth.jobportal.user.dto.UserResponse;

public record AuthResponse(
        String accessToken,
        String tokenType,
        long expiresInSeconds,
        UserResponse user
) {
}
