package com.squad13.apimonolito.services.user;

import com.squad13.apimonolito.DTO.auth.register.RegisterDto;
import com.squad13.apimonolito.DTO.auth.res.ResUserDTO;
import com.squad13.apimonolito.models.user.Papel;
import com.squad13.apimonolito.models.user.Usuario;
import com.squad13.apimonolito.repository.user.PapelRepository;
import com.squad13.apimonolito.repository.user.UsuarioRepository;
import com.squad13.apimonolito.util.enums.PapelEnum;
import com.squad13.apimonolito.util.mapper.UserMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserMapper userMapper;
    @Mock
    private PapelRepository papelRepository;
    @Mock
    private UsuarioRepository usuarioRepository;
    @Mock
    private PasswordEncoder passwordEncoder;

    private UserService userService;

    @BeforeEach
    void setUp() {
        userService = new UserService(userMapper, papelRepository, usuarioRepository, passwordEncoder);
    }

    private Usuario usuarioComNome(String nome, PapelEnum papelEnum) {
        Usuario u = new Usuario();
        u.setId(1L);
        u.setNome(nome);
        u.setSenha("old");
        u.setEmail(nome + "@test.com");
        Papel papel = new Papel();
        papel.setNome(papelEnum);
        u.setPapel(papel);
        return u;
    }

    @Test
    void getAll_shouldReturnAllUsers() {
        Usuario u1 = usuarioComNome("a", PapelEnum.ADMIN);
        Usuario u2 = usuarioComNome("b", PapelEnum.RELATOR);
        when(usuarioRepository.findAll()).thenReturn(List.of(u1, u2));

        List<ResUserDTO> result = userService.getAll();

        assertEquals(2, result.size());
        verify(usuarioRepository).findAll();
    }

    @Test
    void updateUser_shouldThrowWhenUserNotFound() {
        when(usuarioRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(UsernameNotFoundException.class,
                () -> userService.updateUser(99L, new RegisterDto()));
    }

    @Test
    void updateUser_shouldThrowWhenNomeAlreadyExists() {
        RegisterDto dto = new RegisterDto();
        dto.setNome("novoNome");

        Usuario usuario = usuarioComNome("antigo", PapelEnum.ADMIN);

        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));
        when(usuarioRepository.existsByNome("novoNome")).thenReturn(true);

        assertThrows(IllegalArgumentException.class, () -> userService.updateUser(1L, dto));
    }

    @Test
    void updateUser_shouldThrowWhenEmailAlreadyExists() {
        RegisterDto dto = new RegisterDto();
        dto.setEmail("novo@test.com");

        Usuario usuario = usuarioComNome("antigo", PapelEnum.ADMIN);

        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));
        when(usuarioRepository.existsByEmail("novo@test.com")).thenReturn(true);

        assertThrows(IllegalArgumentException.class, () -> userService.updateUser(1L, dto));
    }

    @Test
    void updateUser_shouldThrowWhenPapelNotFound() {
        RegisterDto dto = new RegisterDto();
        dto.setPapel(PapelEnum.REVISOR);

        Usuario usuario = usuarioComNome("antigo", PapelEnum.ADMIN);

        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));
        when(papelRepository.findByNome(PapelEnum.REVISOR)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> userService.updateUser(1L, dto));
    }

    @Test
    void updateUser_shouldUpdateFieldsAndSave() {
        RegisterDto dto = new RegisterDto();
        dto.setNome("novoNome");
        dto.setSenha("novaSenha");
        dto.setEmail("novo@test.com");
        dto.setPapel(PapelEnum.REVISOR);

        Usuario usuario = usuarioComNome("antigo", PapelEnum.ADMIN);
        Papel novoPapel = new Papel();
        novoPapel.setNome(PapelEnum.REVISOR);

        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));
        when(usuarioRepository.existsByNome("novoNome")).thenReturn(false);
        when(usuarioRepository.existsByEmail("novo@test.com")).thenReturn(false);
        when(passwordEncoder.encode("novaSenha")).thenReturn("encoded");
        when(papelRepository.findByNome(PapelEnum.REVISOR)).thenReturn(Optional.of(novoPapel));
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));

        ResUserDTO result = userService.updateUser(1L, dto);

        assertNotNull(result);
        verify(usuarioRepository).save(any(Usuario.class));
    }

    @Test
    void deleteUser_shouldThrowWhenUserNotFound() {
        when(usuarioRepository.existsById(99L)).thenReturn(false);

        assertThrows(UsernameNotFoundException.class, () -> userService.deleteUser(99L));
    }

    @Test
    void deleteUser_shouldDeleteExistingUser() {
        when(usuarioRepository.existsById(1L)).thenReturn(true);

        userService.deleteUser(1L);

        verify(usuarioRepository).deleteById(1L);
    }

    @Test
    void getUsersByPapel_shouldReturnMappedUsers() {
        Usuario admin = usuarioComNome("a", PapelEnum.ADMIN);
        when(usuarioRepository.findByPapel_Nome(PapelEnum.ADMIN)).thenReturn(List.of(admin));

        List<ResUserDTO> result = userService.getUsersByPapel(PapelEnum.ADMIN);

        assertEquals(1, result.size());
        assertEquals(PapelEnum.ADMIN, result.get(0).role());
    }
}
