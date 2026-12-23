package com.crypto.tracker.service.impl;

import com.crypto.tracker.dto.request.LoginRequest;
import com.crypto.tracker.dto.request.RegisterRequest;
import com.crypto.tracker.dto.response.AuthResponse;
import com.crypto.tracker.dto.response.RegisterResponse;
import com.crypto.tracker.dto.response.UserProfileResponse;
import com.crypto.tracker.dto.response.UserSummaryDto;
import com.crypto.tracker.entity.User;
import com.crypto.tracker.exception.DuplicateResourceException;
import com.crypto.tracker.exception.UnauthorizedAccessException;
import com.crypto.tracker.repository.UserRepository;
import com.crypto.tracker.security.AuthenticatedUserProvider;
import com.crypto.tracker.security.JwtUtil;
import com.crypto.tracker.service.AuthService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

/**
 * Default implementation of AuthService using BCrypt password hashing,
 * Spring Security AuthenticationManager, and HS256 JWT generation.
 */
@Service
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;
    private final AuthenticatedUserProvider authenticatedUserProvider;

    public AuthServiceImpl(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            JwtUtil jwtUtil,
            AuthenticatedUserProvider authenticatedUserProvider) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtUtil = jwtUtil;
        this.authenticatedUserProvider = authenticatedUserProvider;
    }

    @Override
    @Transactional
    public RegisterResponse register(RegisterRequest request) {
        String normalizedEmail = request.email().trim().toLowerCase(Locale.ROOT);
        String trimmedName = request.fullName().trim();

        if (userRepository.existsByEmail(normalizedEmail)) {
            throw new DuplicateResourceException("An account with email '" + normalizedEmail + "' already exists");
        }

        String encodedPassword = passwordEncoder.encode(request.password());
        User newUser = new User(trimmedName, normalizedEmail, encodedPassword);
        User savedUser = userRepository.save(newUser);

        return new RegisterResponse(
                savedUser.getId(),
                savedUser.getFullName(),
                savedUser.getEmail(),
                "User registered successfully"
        );
    }

    @Override
    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        String normalizedEmail = request.email().trim().toLowerCase(Locale.ROOT);

        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(normalizedEmail, request.password())
            );
        } catch (AuthenticationException ex) {
            throw new UnauthorizedAccessException("Invalid email or password");
        }

        User user = userRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new UnauthorizedAccessException("Invalid email or password"));

        String token = jwtUtil.generateToken(user);
        UserSummaryDto userSummary = new UserSummaryDto(user.getId(), user.getFullName(), user.getEmail());

        return new AuthResponse(token, "Bearer", userSummary);
    }

    @Override
    @Transactional(readOnly = true)
    public UserProfileResponse getCurrentUserProfile() {
        User currentUser = authenticatedUserProvider.getCurrentUser();
        return new UserProfileResponse(
                currentUser.getId(),
                currentUser.getFullName(),
                currentUser.getEmail(),
                currentUser.getCreatedAt()
        );
    }
}
