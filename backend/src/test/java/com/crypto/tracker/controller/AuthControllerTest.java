package com.crypto.tracker.controller;

import com.crypto.tracker.config.SecurityConfig;
import com.crypto.tracker.dto.request.LoginRequest;
import com.crypto.tracker.dto.request.RegisterRequest;
import com.crypto.tracker.dto.response.AuthResponse;
import com.crypto.tracker.dto.response.RegisterResponse;
import com.crypto.tracker.dto.response.UserProfileResponse;
import com.crypto.tracker.dto.response.UserSummaryDto;
import com.crypto.tracker.entity.User;
import com.crypto.tracker.exception.DuplicateResourceException;
import com.crypto.tracker.exception.GlobalExceptionHandler;
import com.crypto.tracker.exception.UnauthorizedAccessException;
import com.crypto.tracker.security.CustomUserDetailsService;
import com.crypto.tracker.security.JwtAuthFilter;
import com.crypto.tracker.security.JwtUtil;
import com.crypto.tracker.service.AuthService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = AuthController.class)
@Import({SecurityConfig.class, JwtAuthFilter.class, JwtUtil.class, GlobalExceptionHandler.class})
@TestPropertySource(properties = {
        "app.jwt.secret=MDEyMzQ1Njc4OUFCQ0RFRjAxMjM0NTY3ODlBQkNERUY=",
        "app.jwt.expiration-ms=3600000"
})
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private JwtUtil jwtUtil;

    @MockitoBean
    private AuthService authService;

    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;

    @Test
    void registerReturns201CreatedWithValidPayload() throws Exception {
        RegisterRequest req = new RegisterRequest("Asher Mustafa", "asher@example.com", "StrongPass1");
        RegisterResponse res = new RegisterResponse(1L, "Asher Mustafa", "asher@example.com", "User registered successfully");
        when(authService.register(any(RegisterRequest.class))).thenReturn(res);

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.fullName").value("Asher Mustafa"))
                .andExpect(jsonPath("$.email").value("asher@example.com"))
                .andExpect(jsonPath("$.message").value("User registered successfully"));
    }

    @Test
    void registerReturns400WithFieldErrorsWhenPayloadInvalid() throws Exception {
        RegisterRequest invalid = new RegisterRequest("", "bad-email", "123");

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalid)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.validationErrors.fullName").isNotEmpty())
                .andExpect(jsonPath("$.validationErrors.email").isNotEmpty())
                .andExpect(jsonPath("$.validationErrors.password").isNotEmpty());
    }

    @Test
    void registerReturns409ConflictWhenEmailAlreadyExists() throws Exception {
        RegisterRequest req = new RegisterRequest("Asher Mustafa", "asher@example.com", "StrongPass1");
        when(authService.register(any(RegisterRequest.class)))
                .thenThrow(new DuplicateResourceException("An account with email 'asher@example.com' already exists"));

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.error").value("Conflict"));
    }

    @Test
    void loginReturns200WithBearerTokenAndUserSummary() throws Exception {
        LoginRequest req = new LoginRequest("asher@example.com", "StrongPass1");
        AuthResponse res = new AuthResponse(
                "jwt.token.value",
                "Bearer",
                new UserSummaryDto(1L, "Asher Mustafa", "asher@example.com")
        );
        when(authService.login(any(LoginRequest.class))).thenReturn(res);

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("jwt.token.value"))
                .andExpect(jsonPath("$.type").value("Bearer"))
                .andExpect(jsonPath("$.user.id").value(1))
                .andExpect(jsonPath("$.user.fullName").value("Asher Mustafa"))
                .andExpect(jsonPath("$.user.email").value("asher@example.com"));
    }

    @Test
    void loginReturns401UnauthorizedForInvalidCredentials() throws Exception {
        LoginRequest req = new LoginRequest("asher@example.com", "WrongPass");
        when(authService.login(any(LoginRequest.class)))
                .thenThrow(new UnauthorizedAccessException("Invalid email or password"));

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.message").value("Invalid email or password"));
    }

    @Test
    void meReturns401UnauthorizedWithoutBearerToken() throws Exception {
        mockMvc.perform(get("/api/auth/me"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.path").value("/api/auth/me"));
    }

    @Test
    void meReturns200WithUserProfileWhenValidBearerJwtProvided() throws Exception {
        User user = new User("Asher Mustafa", "asher@example.com", "$2a$10$hash");
        user.setId(1L);
        String validJwt = jwtUtil.generateToken(user);

        org.springframework.security.core.userdetails.User springUser =
                new org.springframework.security.core.userdetails.User(
                        "asher@example.com",
                        "$2a$10$hash",
                        List.of(new SimpleGrantedAuthority("ROLE_USER"))
                );
        when(customUserDetailsService.loadUserByUsername("asher@example.com")).thenReturn(springUser);
        when(authService.getCurrentUserProfile()).thenReturn(
                new UserProfileResponse(1L, "Asher Mustafa", "asher@example.com", LocalDateTime.of(2026, 12, 23, 11, 0))
        );

        mockMvc.perform(get("/api/auth/me")
                        .header("Authorization", "Bearer " + validJwt))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.fullName").value("Asher Mustafa"))
                .andExpect(jsonPath("$.email").value("asher@example.com"))
                .andExpect(jsonPath("$.createdAt").isNotEmpty());
    }
}
