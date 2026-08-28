package com.squad13.apimonolito.services.user;

import com.squad13.apimonolito.DTO.auth.register.RegisterDto;
import com.squad13.apimonolito.DTO.auth.res.ResUserDTO;
import com.squad13.apimonolito.exceptions.exceptions.InvalidTokenException;
import com.squad13.apimonolito.exceptions.exceptions.ResourceAlreadyExistsException;
import com.squad13.apimonolito.exceptions.exceptions.ResourceNotFoundException;
import com.squad13.apimonolito.models.user.Papel;
import com.squad13.apimonolito.models.user.Usuario;
import com.squad13.apimonolito.repository.user.PapelRepository;
import com.squad13.apimonolito.repository.user.UsuarioRepository;
import com.squad13.apimonolito.util.enums.PapelEnum;
import jakarta.mail.MessagingException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.io.IOException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AutenticacaoServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;
    @Mock
    private PapelRepository papelRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private TokenService tokenService;
    @Mock
    private EmailService emailService;

    private AutenticacaoService autenticacaoService;

    @BeforeEach
    void setUp() {
        autenticacaoService = new AutenticacaoService(
                usuarioRepository, papelRepository, passwordEncoder, tokenService, emailService);
    }

    private Usuario usuarioComNome(String nome) {
        Usuario u = new Usuario();
        u.setId(1L);
        u.setNome(nome);
        u.setSenha("encoded");
        u.setEmail(nome + "@test.com");
        Papel papel = new Papel();
        papel.setNome(PapelEnum.ADMIN);
        u.setPapel(papel);
        return u;
    }

    @Test
    void findMe_shouldThrowWhenAuthHeaderIsMissing() {
        assertThrows(InvalidTokenException.class, () -> autenticacaoService.findMe(null));
        assertThrows(InvalidTokenException.class, () -> autenticacaoService.findMe("Token sem bearer"));
    }

    @Test
    void findMe_shouldReturnUserByNome() {
        String token = "jwt-token";
        Usuario usuario = usuarioComNome("admin");

        when(tokenService.getSubject(token)).thenReturn("admin");
        when(usuarioRepository.findByNome("admin")).thenReturn(Optional.of(usuario));

        Usuario result = autenticacaoService.findMe("Bearer " + token);

        assertEquals("admin", result.getNome());
        verify(usuarioRepository).findByNome("admin");
    }

    @Test
    void findMe_shouldFallbackToEmailWhenNomeNotFound() {
        String token = "jwt-token";
        Usuario usuario = usuarioComNome("admin");

        when(tokenService.getSubject(token)).thenReturn("admin@test.com");
        when(usuarioRepository.findByNome("admin@test.com")).thenReturn(Optional.empty());
        when(usuarioRepository.findByEmail("admin@test.com")).thenReturn(Optional.of(usuario));

        Usuario result = autenticacaoService.findMe("Bearer " + token);

        assertEquals("admin", result.getNome());
        verify(usuarioRepository).findByEmail("admin@test.com");
    }

    @Test
    void findMe_shouldThrowWhenUserNotFound() {
        String token = "jwt-token";

        when(tokenService.getSubject(token)).thenReturn("naoexiste");
        when(usuarioRepository.findByNome("naoexiste")).thenReturn(Optional.empty());
        when(usuarioRepository.findByEmail("naoexiste")).thenReturn(Optional.empty());

        assertThrows(UsernameNotFoundException.class,
                () -> autenticacaoService.findMe("Bearer " + token));
    }

    @Test
    void loadUserByUsername_shouldReturnUserByNome() {
        Usuario usuario = usuarioComNome("admin");
        when(usuarioRepository.findByNome("admin")).thenReturn(Optional.of(usuario));

        assertEquals(usuario, autenticacaoService.loadUserByUsername("admin"));
    }

    @Test
    void loadUserByUsername_shouldReturnUserByEmail() {
        Usuario usuario = usuarioComNome("admin");
        when(usuarioRepository.findByNome("admin@test.com")).thenReturn(Optional.empty());
        when(usuarioRepository.findByEmail("admin@test.com")).thenReturn(Optional.of(usuario));

        assertEquals(usuario, autenticacaoService.loadUserByUsername("admin@test.com"));
    }

    @Test
    void loadUserByUsername_shouldThrowWhenNotFound() {
        when(usuarioRepository.findByNome("x")).thenReturn(Optional.empty());
        when(usuarioRepository.findByEmail("x")).thenReturn(Optional.empty());

        assertThrows(UsernameNotFoundException.class, () -> autenticacaoService.loadUserByUsername("x"));
    }

    @Test
    void registerUser_shouldThrowWhenNomeAlreadyExists() {
        RegisterDto dto = new RegisterDto();
        dto.setNome("admin");
        dto.setSenha("123456");
        dto.setEmail("a@b.com");
        dto.setPapel(PapelEnum.ADMIN);

        when(usuarioRepository.existsByNome("admin")).thenReturn(true);

        assertThrows(ResourceAlreadyExistsException.class, () -> autenticacaoService.registerUser(dto));
    }

    @Test
    void registerUser_shouldThrowWhenEmailAlreadyExists() {
        RegisterDto dto = new RegisterDto();
        dto.setNome("novo");
        dto.setSenha("123456");
        dto.setEmail("a@b.com");
        dto.setPapel(PapelEnum.ADMIN);

        when(usuarioRepository.existsByNome("novo")).thenReturn(false);
        when(usuarioRepository.existsByEmail("a@b.com")).thenReturn(true);

        assertThrows(ResourceAlreadyExistsException.class, () -> autenticacaoService.registerUser(dto));
    }

    @Test
    void registerUser_shouldThrowWhenPapelNotFound() {
        RegisterDto dto = new RegisterDto();
        dto.setNome("novo");
        dto.setSenha("123456");
        dto.setEmail("a@b.com");
        dto.setPapel(PapelEnum.ADMIN);

        when(usuarioRepository.existsByNome("novo")).thenReturn(false);
        when(usuarioRepository.existsByEmail("a@b.com")).thenReturn(false);
        when(papelRepository.findByNome(PapelEnum.ADMIN)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> autenticacaoService.registerUser(dto));
    }

    @Test
    void registerUser_shouldSaveAndReturnDto() throws IOException, MessagingException {
        RegisterDto dto = new RegisterDto();
        dto.setNome("novo");
        dto.setSenha("123456");
        dto.setEmail("a@b.com");
        dto.setPapel(PapelEnum.ADMIN);

        Papel papel = new Papel();
        papel.setNome(PapelEnum.ADMIN);

        Usuario saved = usuarioComNome("novo");

        when(usuarioRepository.existsByNome("novo")).thenReturn(false);
        when(usuarioRepository.existsByEmail("a@b.com")).thenReturn(false);
        when(papelRepository.findByNome(PapelEnum.ADMIN)).thenReturn(Optional.of(papel));
        when(passwordEncoder.encode("123456")).thenReturn("encoded");
        when(usuarioRepository.save(any(Usuario.class))).thenReturn(saved);
        when(emailService.loadTemplate("created-user/created-user.html")).thenReturn("<html>{{nome}}</html>");
        when(emailService.applyVariables(anyString(), any())).thenReturn("<html>novo</html>");

        ResUserDTO result = autenticacaoService.registerUser(dto);

        assertNotNull(result);
        assertEquals("novo", result.name());
        verify(usuarioRepository).save(any(Usuario.class));
        verify(emailService).sendHtmlMail(anyString(), anyString(), anyString());
    }

    @Test
    void registerUser_shouldNotSendEmailWhenUserHasNoEmail() throws IOException, MessagingException {
        RegisterDto dto = new RegisterDto();
        dto.setNome("novo");
        dto.setSenha("123456");
        dto.setPapel(PapelEnum.ADMIN);

        Papel papel = new Papel();
        papel.setNome(PapelEnum.ADMIN);

        Usuario saved = usuarioComNome("novo");
        saved.setEmail(null);

        when(usuarioRepository.existsByNome("novo")).thenReturn(false);
        when(papelRepository.findByNome(PapelEnum.ADMIN)).thenReturn(Optional.of(papel));
        when(passwordEncoder.encode("123456")).thenReturn("encoded");
        when(usuarioRepository.save(any(Usuario.class))).thenReturn(saved);

        autenticacaoService.registerUser(dto);

        verify(emailService, never()).sendHtmlMail(anyString(), anyString(), anyString());
    }
}
