package com.crypto.tracker.config;

import org.junit.jupiter.api.Test;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class CorsConfigTest {

    private static class TestableCorsRegistry extends CorsRegistry {
        Map<String, CorsConfiguration> getRegisteredConfigurations() {
            return super.getCorsConfigurations();
        }
    }

    @Test
    void corsMappingAllowsFrontendOriginsMethodsAndAuthHeaders() {
        CorsConfig corsConfig = new CorsConfig();
        TestableCorsRegistry registry = new TestableCorsRegistry();

        corsConfig.addCorsMappings(registry);

        Map<String, CorsConfiguration> configs = registry.getRegisteredConfigurations();
        assertTrue(configs.containsKey("/api/**"));

        CorsConfiguration apiCors = configs.get("/api/**");
        assertNotNull(apiCors);
        assertNotNull(apiCors.getAllowedOrigins());
        assertTrue(apiCors.getAllowedOrigins().contains("http://localhost:5173"));
        assertTrue(apiCors.getAllowedOrigins().contains("http://127.0.0.1:5173"));

        assertNotNull(apiCors.getAllowedMethods());
        assertTrue(apiCors.getAllowedMethods().contains("GET"));
        assertTrue(apiCors.getAllowedMethods().contains("POST"));
        assertTrue(apiCors.getAllowedMethods().contains("PUT"));
        assertTrue(apiCors.getAllowedMethods().contains("PATCH"));
        assertTrue(apiCors.getAllowedMethods().contains("DELETE"));
        assertTrue(apiCors.getAllowedMethods().contains("OPTIONS"));

        assertNotNull(apiCors.getAllowedHeaders());
        assertTrue(apiCors.getAllowedHeaders().contains("Authorization"));
        assertTrue(apiCors.getAllowedHeaders().contains("Content-Type"));

        assertNotNull(apiCors.getExposedHeaders());
        assertTrue(apiCors.getExposedHeaders().contains("Content-Disposition"));
        assertEquals(Boolean.TRUE, apiCors.getAllowCredentials());
    }
}
