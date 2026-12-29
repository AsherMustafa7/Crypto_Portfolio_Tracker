package com.crypto.tracker.service;

/** Issues one password recovery code per email and consumes it on success. */
public interface OtpService {
    String generateOtp(String email);
    boolean verifyOtp(String email, String otp);
}
