package com.crypto.tracker.service;

import com.crypto.tracker.dto.request.LoginRequest;
import com.crypto.tracker.dto.request.RegisterRequest;
import com.crypto.tracker.dto.response.AuthResponse;
import com.crypto.tracker.dto.response.RegisterResponse;
import com.crypto.tracker.dto.response.UserProfileResponse;

/**
 * Core authentication operations: user registration, JWT login, and profile retrieval.
 */
public interface AuthService {

    RegisterResponse register(RegisterRequest request);

    AuthResponse login(LoginRequest request);

    UserProfileResponse getCurrentUserProfile();
}
