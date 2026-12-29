package com.crypto.tracker.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** The email address must fit the existing users.email column. */
public record ForgotPasswordRequestDto(
        @NotBlank @Email @Size(max = 180) String email
) {}
