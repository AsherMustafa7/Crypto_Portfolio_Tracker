package com.crypto.tracker.dto.response;

/**
 * Compact user summary embedded inside AuthResponse.
 */
public record UserSummaryDto(
        Long id,
        String fullName,
        String email
) {
}
