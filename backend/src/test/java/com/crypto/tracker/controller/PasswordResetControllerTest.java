package com.crypto.tracker.controller;

import com.crypto.tracker.config.RedisConfig;
import com.crypto.tracker.config.SecurityConfig;
import com.crypto.tracker.entity.User;
import com.crypto.tracker.repository.UserRepository;
import com.crypto.tracker.security.CustomUserDetailsService;
import com.crypto.tracker.security.JwtAuthFilter;
import com.crypto.tracker.security.JwtUtil;
import com.crypto.tracker.service.EmailService;
import com.crypto.tracker.service.impl.OtpServiceImpl;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Use real request validation, security, local OTP storage and BCrypt. */
@WebMvcTest(controllers = PasswordResetController.class, properties = "app.redis.enabled=false")
@Import({SecurityConfig.class, JwtAuthFilter.class, RedisConfig.class, OtpServiceImpl.class})
class PasswordResetControllerTest {
    @Autowired private MockMvc mvc;
    @Autowired private PasswordEncoder encoder;
    @MockitoBean private JwtUtil jwtUtil;
    @MockitoBean private CustomUserDetailsService details;
    @MockitoBean private StringRedisTemplate redis;
    @MockitoBean private UserRepository users;
    @MockitoBean private EmailService mail;

    private final String email = "user@example.com";
    private final User user = new User("Test User", email, "old-hash");

    private ResultActions requestCode() throws Exception {
        return mvc.perform(post("/api/auth/forgot-password").contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"email":"USER@example.com"}
                        """));
    }

    private ResultActions reset(String code) throws Exception {
        return mvc.perform(post("/api/auth/reset-password").contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"email":"user@example.com","otp":"%s","newPassword":"updatedPassword"}
                        """.formatted(code)));
    }

    private String emailedCode() throws Exception {
        when(users.findByEmail(email)).thenReturn(Optional.of(user));
        requestCode().andExpect(status().isOk())
                .andExpect(content().string("{\"message\":\"OTP sent to registered email\"}"));
        var code = ArgumentCaptor.forClass(String.class);
        verify(mail).sendOtpEmail(eq(email), code.capture());
        return code.getValue();
    }

    @Test
    void publicRecoveryNeverReturnsCode() throws Exception {
        assertTrue(emailedCode().matches("[0-9]{6}"));
    }

    @Test
    void unknownEmailGetsSameResponseWithoutMail() throws Exception {
        requestCode().andExpect(status().isOk())
                .andExpect(content().string("{\"message\":\"OTP sent to registered email\"}"));
        verifyNoInteractions(mail);
    }

    @Test
    void savesHashedPasswordAndRejectsReplay() throws Exception {
        String code = emailedCode();
        reset(code).andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Password reset successfully"));
        assertTrue(encoder.matches("updatedPassword", user.getPasswordHash()));
        reset(code).andExpect(status().isBadRequest());
        verify(users, times(1)).save(user);
    }

    @Test
    void incorrectCodeDoesNotChangePassword() throws Exception {
        emailedCode();
        reset("000000").andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Invalid or expired OTP"));
        verify(users, never()).save(any());
        assertEquals("old-hash", user.getPasswordHash());
    }

    @Test
    void rejectsMalformedOtpBeforeLookup() throws Exception {
        reset("abc").andExpect(status().isBadRequest());
        verifyNoInteractions(users);
    }

    @Test
    void invalidEmailDoesNotTriggerDelivery() throws Exception {
        mvc.perform(post("/api/auth/forgot-password").contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"oops\"}")).andExpect(status().isBadRequest());
        verifyNoInteractions(users, mail);
    }
}
