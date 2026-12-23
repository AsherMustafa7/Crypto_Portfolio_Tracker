package com.crypto.tracker.config;

import com.crypto.tracker.controller.HealthController;
import com.crypto.tracker.security.CustomUserDetailsService;
import com.crypto.tracker.security.JwtAuthFilter;
import com.crypto.tracker.security.JwtUtil;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = HealthController.class)
@Import({SecurityConfig.class, JwtAuthFilter.class, JwtUtil.class})
@TestPropertySource(properties = {
        "app.jwt.secret=MDEyMzQ1Njc4OUFCQ0RFRjAxMjM0NTY3ODlBQkNERUY=",
        "app.jwt.expiration-ms=3600000"
})
class SecurityConfigTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;

    @Test
    void passwordEncoderUsesBcryptAndVerifiesPasswords() {
        assertInstanceOf(BCryptPasswordEncoder.class, passwordEncoder);

        String encoded = passwordEncoder.encode("StrongPass#2026");

        assertNotEquals("StrongPass#2026", encoded);
        assertTrue(passwordEncoder.matches("StrongPass#2026", encoded));
        assertFalse(passwordEncoder.matches("WrongPass#2026", encoded));
    }

    @Test
    void publicHealthEndpointIsAccessibleWithoutToken() throws Exception {
        mockMvc.perform(get("/api/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
    }

    @Test
    void protectedEndpointReturnsStructured401JsonWithoutToken() throws Exception {
        mockMvc.perform(get("/api/holdings"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.error").value("Unauthorized"))
                .andExpect(jsonPath("$.path").value("/api/holdings"));
    }
}
