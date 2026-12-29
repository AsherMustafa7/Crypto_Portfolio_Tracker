package com.crypto.tracker.dto.request;

import jakarta.validation.Validation;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/** Validate inputs before they reach the recovery service. */
class ResetPasswordRequestDtoTest {
    private boolean valid(String email, String otp, String password) {
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            return factory.getValidator().validate(new ResetPasswordRequestDto(email, otp, password)).isEmpty();
        }
    }

    @Test
    void validAddress() {
        assertTrue(valid("a@example.com", "123456", "validPass1"));
    }

    @Test
    void missingEmail() {
        assertFalse(valid(null, "123456", "validPass1"));
    }

    @Test
    void blankEmail() {
        assertFalse(valid(" ", "123456", "validPass1"));
    }

    @Test
    void invalidEmail() {
        assertFalse(valid("abc", "123456", "validPass1"));
    }

    @Test
    void longEmail() {
        assertFalse(valid("a".repeat(181) + "@example.com", "123456", "validPass1"));
    }

    @Test
    void invalidCode() {
        assertFalse(valid("a@example.com", "abcd12", "validPass1"));
    }

    @Test
    void shortCode() {
        assertFalse(valid("a@example.com", "123", "validPass1"));
    }

    @Test
    void missingCode() {
        assertFalse(valid("a@example.com", null, "validPass1"));
    }

    @Test
    void shortPassword() {
        assertFalse(valid("a@example.com", "123456", "a"));
    }

    @Test
    void longPassword() {
        assertFalse(valid("a@example.com", "123456", "a".repeat(101)));
    }

    @Test
    void blankPassword() {
        assertFalse(valid("a@example.com", "123456", "      "));
    }
}
