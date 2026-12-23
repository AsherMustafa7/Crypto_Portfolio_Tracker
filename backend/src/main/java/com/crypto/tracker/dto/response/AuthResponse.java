package com.crypto.tracker.dto.response;

/**
 * Response payload returned after successful login (POST /api/auth/login).
 */
public record AuthResponse(
        String token,
        String type,
        UserSummaryDto user
) {
}
