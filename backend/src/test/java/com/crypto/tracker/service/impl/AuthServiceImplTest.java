package com.crypto.tracker.service.impl;

import com.crypto.tracker.dto.request.LoginRequest;
import com.crypto.tracker.dto.request.RegisterRequest;
import com.crypto.tracker.dto.response.AuthResponse;
import com.crypto.tracker.dto.response.RegisterResponse;
import com.crypto.tracker.dto.response.UserProfileResponse;
import com.crypto.tracker.entity.User;
import com.crypto.tracker.exception.DuplicateResourceException;
import com.crypto.tracker.exception.UnauthorizedAccessException;
import com.crypto.tracker.repository.UserRepository;
import com.crypto.tracker.security.AuthenticatedUserProvider;
import com.crypto.tracker.security.JwtUtil;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private JwtUtil jwtUtil;

    @Mock
    private AuthenticatedUserProvider authenticatedUserProvider;

    @InjectMocks
    private AuthServiceImpl authService;

    @Test
    void registerNormalizesEmailHashesPasswordAndReturnsResponse() {
        RegisterRequest request = new RegisterRequest("  Asher Mustafa  ", "  Asher@Example.COM ", "Secret123");

        when(userRepository.existsByEmail("asher@example.com")).thenReturn(false);
        when(passwordEncoder.encode("Secret123")).thenReturn("$2a$10$encodedHash");
        when(userRepository.save(any(User.class))).thenAnswer(inv -> {
            User u = inv.getArgument(0);
            u.setId(10L);
            return u;
        });

        RegisterResponse response = authService.register(request);

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(userCaptor.capture());
        User persisted = userCaptor.getValue();

        assertEquals("Asher Mustafa", persisted.getFullName());
        assertEquals("asher@example.com", persisted.getEmail());
        assertEquals("$2a$10$encodedHash", persisted.getPasswordHash());
        assertEquals("USER", persisted.getRole());

        assertEquals(10L, response.id());
        assertEquals("Asher Mustafa", response.fullName());
        assertEquals("asher@example.com", response.email());
        assertEquals("User registered successfully", response.message());
    }

    @Test
    void registerThrowsDuplicateResourceWhenEmailExists() {
        RegisterRequest request = new RegisterRequest("Asher", "asher@example.com", "Secret123");
        when(userRepository.existsByEmail("asher@example.com")).thenReturn(true);

        assertThrows(DuplicateResourceException.class, () -> authService.register(request));
        verify(userRepository, never()).save(any());
    }

    @Test
    void loginAuthenticatesAndReturnsBearerTokenWithUserSummary() {
        LoginRequest request = new LoginRequest("  Asher@Example.COM ", "Secret123");
        User user = new User("Asher Mustafa", "asher@example.com", "$2a$10$encodedHash");
        user.setId(5L);

        when(userRepository.findByEmail("asher@example.com")).thenReturn(Optional.of(user));
        when(jwtUtil.generateToken(user)).thenReturn("signed-jwt-token");

        AuthResponse response = authService.login(request);

        verify(authenticationManager).authenticate(
                new UsernamePasswordAuthenticationToken("asher@example.com", "Secret123")
        );
        assertEquals("signed-jwt-token", response.token());
        assertEquals("Bearer", response.type());
        assertEquals(5L, response.user().id());
        assertEquals("Asher Mustafa", response.user().fullName());
        assertEquals("asher@example.com", response.user().email());
    }

    @Test
    void loginThrowsUnauthorizedOnBadCredentials() {
        LoginRequest request = new LoginRequest("asher@example.com", "WrongPass");
        when(authenticationManager.authenticate(any()))
                .thenThrow(new BadCredentialsException("Bad credentials"));

        assertThrows(UnauthorizedAccessException.class, () -> authService.login(request));
        verifyNoInteractions(jwtUtil);
    }

    @Test
    void loginThrowsUnauthorizedWhenUserRecordMissingAfterAuth() {
        LoginRequest request = new LoginRequest("ghost@example.com", "Secret123");
        when(userRepository.findByEmail("ghost@example.com")).thenReturn(Optional.empty());

        assertThrows(UnauthorizedAccessException.class, () -> authService.login(request));
        verifyNoInteractions(jwtUtil);
    }

    @Test
    void getCurrentUserProfileMapsAuthenticatedUser() {
        LocalDateTime createdAt = LocalDateTime.of(2026, 12, 23, 11, 0);
        User user = new User("Asher Mustafa", "asher@example.com", "$2a$10$hash");
        user.setId(7L);
        user.setCreatedAt(createdAt);

        when(authenticatedUserProvider.getCurrentUser()).thenReturn(user);

        UserProfileResponse profile = authService.getCurrentUserProfile();

        assertEquals(7L, profile.id());
        assertEquals("Asher Mustafa", profile.fullName());
        assertEquals("asher@example.com", profile.email());
        assertEquals(createdAt, profile.createdAt());
    }
}
