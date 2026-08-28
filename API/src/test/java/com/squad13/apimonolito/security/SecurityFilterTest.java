package com.squad13.apimonolito.security;

import com.squad13.apimonolito.models.user.Papel;
import com.squad13.apimonolito.models.user.Usuario;
import com.squad13.apimonolito.repository.user.UsuarioRepository;
import com.squad13.apimonolito.services.user.TokenService;
import com.squad13.apimonolito.util.enums.PapelEnum;
import jakarta.servlet.FilterChain;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SecurityFilterTest {

    @Mock
    private TokenService tokenService;
    @Mock
    private UsuarioRepository usuarioRepository;

    private SecurityFilter securityFilter;

    @BeforeEach
    void setUp() {
        securityFilter = new SecurityFilter();
        ReflectionTestUtils.setField(securityFilter, "tokenService", tokenService);
        ReflectionTestUtils.setField(securityFilter, "usuarioRepository", usuarioRepository);
        SecurityContextHolder.clearContext();
    }

    private Usuario usuarioComPapel(PapelEnum papel) {
        Usuario u = new Usuario();
        u.setNome("admin");
        u.setSenha("encoded");
        Papel p = new Papel();
        p.setNome(papel);
        u.setPapel(p);
        return u;
    }

    @Test
    void doFilter_shouldNotAuthenticateWhenNoToken() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();
        MockFilterChain chain = new MockFilterChain();

        securityFilter.doFilter(request, response, chain);

        assertNull(SecurityContextHolder.getContext().getAuthentication());
        assertTrue(chain.getRequest() == request);
    }

    @Test
    void doFilter_shouldAuthenticateWithValidToken() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer jwt-token");
        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain chain = mock(FilterChain.class);

        Usuario usuario = usuarioComPapel(PapelEnum.ADMIN);
        when(tokenService.getSubject("jwt-token")).thenReturn("admin");
        when(usuarioRepository.findByNome("admin")).thenReturn(Optional.of(usuario));

        securityFilter.doFilter(request, response, chain);

        var auth = SecurityContextHolder.getContext().getAuthentication();
        assertNotNull(auth);
        assertTrue(auth instanceof UsernamePasswordAuthenticationToken);
        assertEquals(usuario, auth.getPrincipal());
        verify(chain).doFilter(request, response);
    }

    @Test
    void recoverToken_shouldReturnNullWhenHeaderAbsent() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain chain = mock(FilterChain.class);

        securityFilter.doFilter(request, response, chain);

        verify(tokenService, never()).getSubject(anyString());
        verify(chain).doFilter(request, response);
    }
}
