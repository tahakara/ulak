package dev.tahakara.ulak.service;

import dev.tahakara.ulak.model.Mail;
import jakarta.mail.internet.MimeMessage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mail.javamail.JavaMailSender;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MailSenderServiceTest {

    @Mock
    private JavaMailSender mailSender;

    @Mock
    private MimeMessage mimeMessage;

    private MailSenderService mailSenderService;

    @BeforeEach
    void setUp() {
        mailSenderService = new MailSenderService(mailSender);
    }

    @Test
    void shouldSendMailSuccessfully() throws Exception {
        // Given
        when(mailSender.createMimeMessage()).thenReturn(mimeMessage);
        Mail mail = createValidMail();

        // When & Then
        assertDoesNotThrow(() -> mailSenderService.sendMail(mail));
        verify(mailSender).send(any(MimeMessage.class));
    }

    @Test
    void shouldThrowExceptionWhenMailSendingFails() {
        // Given
        when(mailSender.createMimeMessage()).thenReturn(mimeMessage);
        doThrow(new RuntimeException("SMTP Error")).when(mailSender).send(any(MimeMessage.class));
        Mail mail = createValidMail();

        // When & Then
        assertThrows(Exception.class, () -> mailSenderService.sendMail(mail));
    }

    private Mail createValidMail() {
        Mail mail = new Mail();
        mail.setFrom("sender@example.com");
        mail.setTo(Arrays.asList("recipient@example.com"));
        mail.setSubject("Test Subject");
        mail.setText("Test content");
        return mail;
    }
}