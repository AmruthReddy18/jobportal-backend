package com.amruth.jobportal;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;

class PasswordEncoderTest {
    @Test
    void bcryptHashMatchesOnlyTheOriginalPassword() {
        var encoder = new BCryptPasswordEncoder();
        String hash = encoder.encode("long-enough-test-password");

        assertNotEquals("long-enough-test-password", hash);
        assertTrue(encoder.matches("long-enough-test-password", hash));
        assertFalse(encoder.matches("wrong-password", hash));
    }
}
