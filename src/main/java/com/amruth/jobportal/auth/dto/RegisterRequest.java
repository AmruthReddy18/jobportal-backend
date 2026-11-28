package com.amruth.jobportal.auth.dto;

import com.amruth.jobportal.user.entity.Role;
import jakarta.validation.constraints.*;

public record RegisterRequest(

        @NotBlank(message = "Full name is required")
        @Size(max = 100, message = "Full name must be at most 100 characters")
        String fullName,

        @NotBlank(message = "Email is required")
        @Email(message = "Email format is invalid")
        @Size(max = 150, message = "Email must be at most 150 characters")
        String email,

        @NotBlank(message = "Password is required")                     // required + length between 8 and 72, with messages
        @Size(min = 12, max = 72, message = "Password must be between 12 and 72 characters")
        String password,



        @NotNull(message = "Role should not be blank")
        Role role


) {
    @Override
    public String toString() {
        return "RegisterRequest[email=" + email + ", role=" + role + "]";
    }
}
