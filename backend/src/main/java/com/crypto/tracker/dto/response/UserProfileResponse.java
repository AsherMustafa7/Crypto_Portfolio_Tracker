package com.crypto.tracker.dto.response;

import java.time.LocalDateTime;

/**
 * Authenticated user profile payload returned by GET /api/auth/me.
 */
public record UserProfileResponse(
        Long id,
        String fullName,
        String email,
        LocalDateTime createdAt
) {
}
