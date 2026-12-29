package com.crypto.tracker.dto.request;

import jakarta.validation.Validation;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/** Validate inputs before they reach the recovery service. */
class ForgotPasswordRequestDtoTest {
    private boolean valid(String email) {
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            return factory.getValidator().validate(new ForgotPasswordRequestDto(email)).isEmpty();
        }
    }

    @Test
    void validAddress() {
        assertTrue(valid("a@example.com"));
    }

    @Test
    void missingEmail() {
        assertFalse(valid(null));
    }

    @Test
    void blankEmail() {
        assertFalse(valid(" "));
    }

    @Test
    void invalidEmail() {
        assertFalse(valid("abc"));
    }

    @Test
    void longEmail() {
        assertFalse(valid("a".repeat(181) + "@example.com"));
    }
}
