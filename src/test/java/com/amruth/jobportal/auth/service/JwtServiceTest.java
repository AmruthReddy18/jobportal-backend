package com.amruth.jobportal.auth.service;

import com.amruth.jobportal.config.JwtProperties;
import com.amruth.jobportal.user.entity.Role;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {
    private final JwtService jwtService = new JwtService(new JwtProperties(
            "unit-test-secret-key-with-at-least-32-characters", 10));

    @Test
    void generatedTokenContainsSubjectAndRoleAndVerifies() {
        String token = jwtService.generateToken("candidate@example.test", Role.JOB_SEEKER);

        assertTrue(jwtService.isTokenValid(token));
        assertEquals("candidate@example.test", jwtService.extractEmail(token));
        assertEquals(Role.JOB_SEEKER, jwtService.extractRole(token));
    }

    @Test
    void malformedAndTamperedTokensAreRejected() {
        String token = jwtService.generateToken("candidate@example.test", Role.JOB_SEEKER);
        String tampered = token.substring(0, token.length() - 3) + "xyz";

        assertFalse(jwtService.isTokenValid("not.a.jwt"));
        assertFalse(jwtService.isTokenValid(tampered));
    }
}
