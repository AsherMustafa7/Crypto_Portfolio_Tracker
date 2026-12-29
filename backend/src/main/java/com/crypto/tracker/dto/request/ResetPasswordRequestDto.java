package com.crypto.tracker.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Match the registration password policy and require a six-digit code. */
public record ResetPasswordRequestDto(
        @NotBlank @Email @Size(max = 180) String email,
        @NotBlank @Pattern(regexp = "[0-9]{6}", message = "OTP must contain six digits") String otp,
        @NotBlank @Size(min = 6, max = 100) String newPassword
) {
    // Avoid exposing credentials when a request is logged during validation.
    @Override
    public String toString() {
        return "ResetPasswordRequestDto[redacted]";
    }
}
