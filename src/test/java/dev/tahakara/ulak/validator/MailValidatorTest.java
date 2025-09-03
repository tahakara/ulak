package dev.tahakara.ulak.validator;

import dev.tahakara.ulak.model.Mail;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;

class MailValidatorTest {

    private MailValidator mailValidator;

    @BeforeEach
    void setUp() {
        mailValidator = new MailValidator();
    }

    @Test
    void shouldValidateValidMail() {
        Mail mail = createValidMail();

        assertDoesNotThrow(() -> mailValidator.validateMail(mail));
    }

    @Test
    void shouldThrowExceptionWhenMailIsNull() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> mailValidator.validateMail(null)
        );
        assertEquals("Mail object cannot be null", exception.getMessage());
    }

    @Test
    void shouldThrowExceptionWhenToIsEmpty() {
        Mail mail = createValidMail();
        mail.setTo(Collections.emptyList());

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> mailValidator.validateMail(mail)
        );
        assertEquals("Recipients cannot be empty", exception.getMessage());
    }

    @Test
    void shouldThrowExceptionWhenFromIsEmpty() {
        Mail mail = createValidMail();
        mail.setFrom("");

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> mailValidator.validateMail(mail)
        );
        assertEquals("Sender cannot be empty", exception.getMessage());
    }

    @Test
    void shouldThrowExceptionWhenSubjectIsEmpty() {
        Mail mail = createValidMail();
        mail.setSubject("");

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> mailValidator.validateMail(mail)
        );
        assertEquals("Subject cannot be empty", exception.getMessage());
    }

    @Test
    void shouldThrowExceptionWhenContentIsEmpty() {
        Mail mail = createValidMail();
        mail.setText("");
        mail.setHtml("");

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> mailValidator.validateMail(mail)
        );
        assertEquals("Email content (text or html) cannot be empty", exception.getMessage());
    }

    @Test
    void shouldThrowExceptionWhenEmailFormatIsInvalid() {
        Mail mail = createValidMail();
        mail.setTo(Arrays.asList("invalid-email"));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> mailValidator.validateMail(mail)
        );
        assertTrue(exception.getMessage().contains("invalid email address"));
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
