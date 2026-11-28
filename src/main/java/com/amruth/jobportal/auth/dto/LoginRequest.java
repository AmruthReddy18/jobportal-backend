package com.amruth.jobportal.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @NotBlank(message = "Email is Required")
        @Email(message = "Email should be valid")
        String email,
        @NotBlank (message = "Password should be valid")
        String password
) {
    @Override
    public  String toString(){
        return "LoginReq[email"+email+"]";
    }
}
