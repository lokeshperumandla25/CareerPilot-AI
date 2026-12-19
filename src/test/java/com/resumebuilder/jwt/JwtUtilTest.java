package com.resumebuilder.jwt;

import org.junit.jupiter.api.Test;

import com.resumebuilder.jwt.JwtUtil;

import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

class JwtUtilTest {

    private static final String TEST_SECRET =
            "CareerPilotTestSecretKey12345678901234567890";

    @Test
    void shouldGenerateAndExtractEmailFromValidToken() {

        JwtUtil jwtUtil = new JwtUtil(TEST_SECRET, 60000);

        String token = jwtUtil.generateToken("test@example.com");

        assertNotNull(token);
        assertEquals(
                "test@example.com",
                jwtUtil.extractEmail(token)
        );
    }

    @Test
    void shouldValidateCorrectTokenAndEmail() {

        JwtUtil jwtUtil = new JwtUtil(TEST_SECRET, 60000);

        String token = jwtUtil.generateToken("test@example.com");

        assertTrue(
                jwtUtil.validateToken(token, "test@example.com")
        );

        assertFalse(
                jwtUtil.validateToken(token, "another@example.com")
        );
    }

    @Test
    void shouldRejectExpiredToken() throws InterruptedException {

        JwtUtil jwtUtil = new JwtUtil(TEST_SECRET, 1);

        String token = jwtUtil.generateToken("test@example.com");

        Thread.sleep(20);

        assertFalse(
                jwtUtil.validateToken(token, "test@example.com")
        );
    }

    @Test
    void shouldRejectTokenSignedWithDifferentSecret() {

        JwtUtil firstJwtUtil = new JwtUtil(TEST_SECRET, 60000);

        JwtUtil secondJwtUtil = new JwtUtil(
                "DifferentTestSecretKey12345678901234567890",
                60000
        );

        String token = firstJwtUtil.generateToken("test@example.com");

        assertFalse(
                secondJwtUtil.validateToken(token, "test@example.com")
        );
    }

    @Test
    void shouldRejectMalformedToken() {

        JwtUtil jwtUtil = new JwtUtil(TEST_SECRET, 60000);

        assertFalse(
                jwtUtil.validateToken(
                        "invalid.test.token",
                        "test@example.com"
                )
        );
    }

    @Test
    void shouldRejectSecretShorterThan32Characters() {

        assertThrows(
                IllegalStateException.class,
                () -> new JwtUtil("short-secret", 60000)
        );
    }
}
