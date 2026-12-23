package com.crypto.tracker.dto.response;

/**
 * Response payload returned after successful registration (201 Created).
 */
public record RegisterResponse(
        Long id,
        String fullName,
        String email,
        String message
) {
}
