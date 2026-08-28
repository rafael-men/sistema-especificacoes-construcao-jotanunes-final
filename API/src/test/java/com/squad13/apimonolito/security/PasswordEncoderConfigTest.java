package com.squad13.apimonolito.security;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;

class PasswordEncoderConfigTest {

    private final PasswordEncoderConfig config = new PasswordEncoderConfig();

    @Test
    void passwordEncoder_shouldReturnBCryptEncoder() {
        PasswordEncoder encoder = config.passwordEncoder();

        assertTrue(encoder instanceof BCryptPasswordEncoder);
    }

    @Test
    void passwordEncoder_shouldEncodeAndMatch() {
        PasswordEncoder encoder = config.passwordEncoder();

        String hash = encoder.encode("minha-senha");

        assertNotEquals("minha-senha", hash);
        assertTrue(encoder.matches("minha-senha", hash));
        assertFalse(encoder.matches("outra", hash));
    }
}
