package com.amruth.jobportal.auth.controller;

import com.amruth.jobportal.auth.dto.AuthResponse;
import com.amruth.jobportal.auth.dto.LoginRequest;
import com.amruth.jobportal.auth.dto.RegisterRequest;
import com.amruth.jobportal.auth.service.Authservice;
import com.amruth.jobportal.common.response.APIresponse;
import com.amruth.jobportal.user.dto.UserResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final Authservice authservice;

    @PostMapping("/register")
    public ResponseEntity<APIresponse<UserResponse>> register(
            @Valid @RequestBody RegisterRequest request) {

        UserResponse user = authservice.register(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(APIresponse.success("User registered successfully", user));
    }

    @PostMapping("/login")
    public ResponseEntity<APIresponse<AuthResponse>> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(APIresponse.success("Login successful", authservice.login(request)));
    }

    @GetMapping("/me")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<APIresponse<UserResponse>> me(@AuthenticationPrincipal UserDetails user) {
        return ResponseEntity.ok(APIresponse.success(authservice.currentUser(user.getUsername())));
    }
}
