package com.crypto.tracker.controller;

import com.crypto.tracker.dto.request.ForgotPasswordRequestDto;
import com.crypto.tracker.dto.request.ResetPasswordRequestDto;
import com.crypto.tracker.entity.User;
import com.crypto.tracker.repository.UserRepository;
import com.crypto.tracker.service.EmailService;
import com.crypto.tracker.service.OtpService;
import jakarta.validation.Valid;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Locale;
import java.util.Map;

/** Public password recovery endpoints. No login token is needed. */
@RestController
@RequestMapping("/api/auth")
public class PasswordResetController {
    private final UserRepository users;
    private final OtpService otpService;
    private final EmailService emailService;
    private final PasswordEncoder encoder;

    public PasswordResetController(UserRepository users, OtpService otpService,
                                   EmailService emailService, PasswordEncoder encoder) {
        this.users = users;
        this.otpService = otpService;
        this.emailService = emailService;
        this.encoder = encoder;
    }

    @PostMapping("/forgot-password")
    public Map<String, String> forgotPassword(@Valid @RequestBody ForgotPasswordRequestDto request) {
        String email = request.email().trim().toLowerCase(Locale.ROOT);
        users.findByEmail(email).ifPresent(user -> {
            String code = otpService.generateOtp(user.getEmail());
            emailService.sendOtpEmail(user.getEmail(), code);
        });
        // Return the same response for unknown emails and never expose the code.
        return Map.of("message", "OTP sent to registered email");
    }

    @PostMapping("/reset-password")
    public Map<String, String> resetPassword(@Valid @RequestBody ResetPasswordRequestDto request) {
        String email = request.email().trim().toLowerCase(Locale.ROOT);
        if (!otpService.verifyOtp(email, request.otp())) {
            throw new IllegalArgumentException("Invalid or expired OTP");
        }
        User user = users.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Invalid or expired OTP"));
        // Use the same BCrypt encoder as registration and login.
        user.setPasswordHash(encoder.encode(request.newPassword()));
        users.save(user);
        return Map.of("message", "Password reset successfully");
    }
}
