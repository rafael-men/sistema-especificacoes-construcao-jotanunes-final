package com.squad13.apimonolito.services.user;

import com.squad13.apimonolito.models.user.Usuario;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;

class TokenServiceTest {

    private TokenService tokenService;

    @BeforeEach
    void setUp() {
        tokenService = new TokenService();
        ReflectionTestUtils.setField(tokenService, "secret", "secret-00000000000000000000000000000");
    }

    @Test
    void generateToken_shouldReturnJwtWithSubject() {
        Usuario usuario = new Usuario();
        usuario.setNome("admin");

        String token = tokenService.generateToken(usuario);

        assertNotNull(token);
        assertTrue(token.split("\\.").length == 3, "Token JWT deve ter 3 partes");
        assertEquals("admin", tokenService.getSubject(token));
    }

    @Test
    void getSubject_shouldReturnUsernameForValidToken() {
        Usuario usuario = new Usuario();
        usuario.setNome("relator");

        String token = tokenService.generateToken(usuario);

        assertEquals("relator", tokenService.getSubject(token));
    }

    @Test
    void getSubject_shouldThrowForInvalidToken() {
        assertThrows(Exception.class, () -> tokenService.getSubject("invalid.token.value"));
    }
}
