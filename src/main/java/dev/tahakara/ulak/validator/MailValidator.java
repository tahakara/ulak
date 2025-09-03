package dev.tahakara.ulak.validator;

import dev.tahakara.ulak.model.Mail;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.regex.Pattern;

@Slf4j
@Component
public class MailValidator {

    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[A-Za-z0-9+_.-]+@([A-Za-z0-9.-]+\\.[A-Za-z]{2,})$"
    );

    public void validateMail(Mail mail) {
        if (mail == null) {
            throw new IllegalArgumentException("Mail object cannot be null");
        }
        validateBasicFields(mail);
        validateContent(mail);
        validateEmailAddresses(mail);
        validateAttachments(mail);
    }

    private void validateBasicFields(Mail mail) {
        if (mail.getTo() == null || mail.getTo().isEmpty()) {
            throw new IllegalArgumentException("Recipients cannot be empty");
        }
        if (!StringUtils.hasText(mail.getFrom())) {
            throw new IllegalArgumentException("Sender cannot be empty");
        }
        if (!StringUtils.hasText(mail.getSubject())) {
            throw new IllegalArgumentException("Subject cannot be empty");
        }
    }

    private void validateContent(Mail mail) {
        if (!StringUtils.hasText(mail.getText()) && !StringUtils.hasText(mail.getHtml())) {
            throw new IllegalArgumentException("Email content (text or html) cannot be empty");
        }
    }

    private void validateEmailAddresses(Mail mail) {
        validateEmailList(mail.getTo(), "To");
        if (mail.getCc() != null && !mail.getCc().isEmpty()) {
            validateEmailList(mail.getCc(), "CC");
        }
        if (mail.getBcc() != null && !mail.getBcc().isEmpty()) {
            validateEmailList(mail.getBcc(), "BCC");
        }
        if (StringUtils.hasText(mail.getReplyTo())) {
            validateSingleEmail(mail.getReplyTo(), "ReplyTo");
        }
        if (StringUtils.hasText(mail.getFrom())) {
            validateSingleEmail(mail.getFrom(), "From");
        }
    }

    private void validateAttachments(Mail mail) {
        if (mail.getAttachments() != null) {
            for (Mail.Attachment attachment : mail.getAttachments()) {
                if (attachment.getContent() == null) {
                    throw new IllegalArgumentException("Attachment content cannot be null");
                }
                if (!StringUtils.hasText(attachment.getFileName())) {
                    throw new IllegalArgumentException("Attachment filename cannot be empty");
                }
            }
        }
    }

    private void validateEmailList(List<String> emails, String fieldName) {
        for (String email : emails) {
            if (!StringUtils.hasText(email)) {
                throw new IllegalArgumentException(fieldName + " contains empty email address");
            }
            validateSingleEmail(email, fieldName);
        }
    }

    private void validateSingleEmail(String email, String fieldName) {
        if (!EMAIL_PATTERN.matcher(email).matches()) {
            throw new IllegalArgumentException(fieldName + " contains invalid email address: " + email);
        }
    }
}