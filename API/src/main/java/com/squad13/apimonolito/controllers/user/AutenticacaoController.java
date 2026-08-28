package com.squad13.apimonolito.controllers.user;

import com.squad13.apimonolito.DTO.auth.login.LoginRequestDTO;
import com.squad13.apimonolito.DTO.auth.register.RegisterDto;
import com.squad13.apimonolito.DTO.auth.res.MeUserDTO;
import com.squad13.apimonolito.DTO.auth.res.ResUserDTO;
import com.squad13.apimonolito.models.user.Usuario;
import com.squad13.apimonolito.services.user.AutenticacaoService;
import com.squad13.apimonolito.services.user.EmailService;
import com.squad13.apimonolito.services.user.TokenService;
import jakarta.mail.MessagingException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.time.Duration;

@RestController
@RequestMapping("api/user")
@RequiredArgsConstructor
public class AutenticacaoController {

    private final AuthenticationManager authenticationManager;

    private final AutenticacaoService authService;

    private final TokenService tokenService;

    private final EmailService emailService;

    public static final String AUTH_COOKIE = "AUTH_TOKEN";

    @Value("${app.security.cookie.secure:false}")
    private boolean cookieSecure;

    @GetMapping("/auth/me")
    public ResponseEntity<MeUserDTO> me() {
        var authentication = org.springframework.security.core.context.SecurityContextHolder
                .getContext().getAuthentication();
        Usuario usuario = (Usuario) authentication.getPrincipal();
        return ResponseEntity.ok(MeUserDTO.from(usuario));
    }

    @PostMapping("/auth/login")
    public ResponseEntity<Void> login(@RequestBody LoginRequestDTO data) {
        if (data.email() == null && data.username() == null) return ResponseEntity.badRequest().build();
        var identifier = data.username() == null ? data.email() : data.username();

        var usernamePassword = new UsernamePasswordAuthenticationToken(identifier, data.password());

        var auth = this.authenticationManager.authenticate(usernamePassword);

        var token = tokenService.generateToken((Usuario) auth.getPrincipal());

        ResponseCookie cookie = ResponseCookie.from(AUTH_COOKIE, token)
                .httpOnly(true)
                .secure(cookieSecure)
                .sameSite("Lax")
                .path("/")
                .maxAge(Duration.ofHours(5))
                .build();

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cookie.toString())
                .build();
    }

    @PostMapping("/auth/logout")
    public ResponseEntity<Void> logout() {
        ResponseCookie clearCookie = ResponseCookie.from(AUTH_COOKIE, "")
                .httpOnly(true)
                .secure(cookieSecure)
                .sameSite("Lax")
                .path("/")
                .maxAge(0)
                .build();

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, clearCookie.toString())
                .build();
    }

    @PostMapping("/auth/register")
    public ResponseEntity<ResUserDTO> registrarUsuario(@Valid @RequestBody RegisterDto dto) throws IOException, MessagingException {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(authService.registerUser(dto));
    }
}
