package com.squad13.apimonolito.services.user;

import jakarta.mail.Session;
import jakarta.mail.internet.MimeMessage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmailServiceTest {

    @Mock
    private JavaMailSender mailSender;

    private EmailService emailService;

    @BeforeEach
    void setUp() {
        emailService = new EmailService(mailSender);
        ReflectionTestUtils.setField(emailService, "from", "no-reply@test.com");
    }

    @Test
    void sendHtmlMail_shouldDelegateToMailSender() throws Exception {
        MimeMessage message = new MimeMessage((Session) null);
        when(mailSender.createMimeMessage()).thenReturn(message);

        emailService.sendHtmlMail("dest@test.com", "Assunto", "<p>conteudo</p>");

        verify(mailSender).send(message);
    }

    @Test
    void loadTemplate_shouldReturnFileContent() {
        String content = emailService.loadTemplate("created-user/created-user.html");

        assertNotNull(content);
        assertFalse(content.isBlank());
    }

    @Test
    void loadTemplate_shouldThrowWhenFileNotFound() {
        assertThrows(RuntimeException.class, () -> emailService.loadTemplate("nao-existe.html"));
    }

    @Test
    void applyVariables_shouldReplacePlaceholders() {
        String template = "<p>Olá {{nome}}, seu email é {{email}}</p>";
        Map<String, String> values = Map.of("nome", "Joao", "email", "joao@test.com");

        String result = emailService.applyVariables(template, values);

        assertTrue(result.contains("Olá Joao"));
        assertTrue(result.contains("joao@test.com"));
        assertFalse(result.contains("{{nome}}"));
    }
}
