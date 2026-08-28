package com.squad13.apimonolito.security;

import com.squad13.apimonolito.security.SecurityConfig;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SecurityConfigTest {

    private final SecurityConfig securityConfig = new SecurityConfig();

    private CorsConfiguration corsFor(List<String> origins) {
        ReflectionTestUtils.setField(securityConfig, "allowedOrigins", origins);
        CorsConfigurationSource source = securityConfig.corsConfigurationSource();
        CorsConfiguration config = ((UrlBasedCorsConfigurationSource) source)
                .getCorsConfiguration(new MockHttpServletRequest());
        return config;
    }

    @Test
    void cors_shouldAllowAnyPatternWhenWildcard() {
        CorsConfiguration config = corsFor(List.of("*"));

        assertNotNull(config);
        assertTrue(config.getAllowedOriginPatterns().contains("*"));
        assertTrue(config.getAllowCredentials());
    }

    @Test
    void cors_shouldAllowAnyPatternWhenEmptyList() {
        CorsConfiguration config = corsFor(List.of());

        assertNotNull(config);
        assertTrue(config.getAllowedOriginPatterns().contains("*"));
    }

    @Test
    void cors_shouldSetExplicitOrigins() {
        CorsConfiguration config = corsFor(List.of("http://localhost:5173"));

        assertNotNull(config);
        assertTrue(config.getAllowedOrigins().contains("http://localhost:5173"));
        assertTrue(config.getAllowCredentials());
    }
}
