package com.crypto.tracker.security;

import com.crypto.tracker.entity.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class JwtUtilTest {

    // 32-byte Base64 test key (256-bit HS256)
    private static final String TEST_SECRET = "MDEyMzQ1Njc4OUFCQ0RFRjAxMjM0NTY3ODlBQkNERUY=";
    private static final String DIFFERENT_SECRET = "RkVEQ0JBOTg3NjU0MzIxMEZFRENCQTk4NzY1NDMyMTA=";

    private JwtUtil jwtUtil;
    private User sampleUser;

    @BeforeEach
    void setUp() {
        jwtUtil = new JwtUtil(TEST_SECRET, 3_600_000L);
        sampleUser = new User("Asher Mustafa", "asher@example.com", "hashed-secret");
        sampleUser.setId(7L);
        sampleUser.setRole("USER");
    }

    @Test
    void generateTokenAndExtractClaimsSucceeds() {
        String token = jwtUtil.generateToken(sampleUser);

        assertNotNull(token);
        assertFalse(token.isBlank());
        assertTrue(jwtUtil.isTokenValid(token));
        assertEquals("asher@example.com", jwtUtil.extractEmail(token));
        assertEquals(7L, jwtUtil.extractUserId(token));
    }

    @Test
    void isTokenValidReturnsFalseForExpiredToken() {
        JwtUtil expiredJwtUtil = new JwtUtil(TEST_SECRET, -1_000L);
        String expiredToken = expiredJwtUtil.generateToken(sampleUser);

        assertFalse(jwtUtil.isTokenValid(expiredToken));
    }

    @Test
    void isTokenValidReturnsFalseForTokenSignedWithDifferentSecret() {
        JwtUtil otherJwtUtil = new JwtUtil(DIFFERENT_SECRET, 3_600_000L);
        String foreignToken = otherJwtUtil.generateToken(sampleUser);

        assertFalse(jwtUtil.isTokenValid(foreignToken));
    }

    @Test
    void isTokenValidReturnsFalseForTamperedMalformedOrBlankToken() {
        String validToken = jwtUtil.generateToken(sampleUser);
        String tamperedToken = validToken.substring(0, validToken.length() - 4) + "XXXX";

        assertFalse(jwtUtil.isTokenValid(tamperedToken));
        assertFalse(jwtUtil.isTokenValid("not.a.jwt"));
        assertFalse(jwtUtil.isTokenValid(""));
        assertFalse(jwtUtil.isTokenValid("   "));
        assertFalse(jwtUtil.isTokenValid(null));
    }
}
