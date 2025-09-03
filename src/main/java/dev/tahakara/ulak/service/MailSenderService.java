package dev.tahakara.ulak.service;

import dev.tahakara.ulak.model.Mail;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import jakarta.mail.util.ByteArrayDataSource;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class MailSenderService {

    private final JavaMailSender mailSender;

    public void sendMail(Mail mail) throws MessagingException {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            setBasicProperties(helper, mail);
            setContent(helper, mail);
            setHeaders(message, mail);
            addAttachments(helper, mail);

            mailSender.send(message);
            log.info("Email sent successfully to: {} with subject: {}", mail.getTo(), mail.getSubject());

        } catch (MessagingException e) {
            log.error("Failed to send email to: {} with subject: {}", mail.getTo(), mail.getSubject(), e);
            throw e;
        }
    }

    private void setBasicProperties(MimeMessageHelper helper, Mail mail) throws MessagingException {
        helper.setFrom(mail.getFrom());
        helper.setTo(mail.getTo().toArray(new String[0]));

        if (mail.getCc() != null && !mail.getCc().isEmpty()) {
            helper.setCc(mail.getCc().toArray(new String[0]));
        }
        if (mail.getBcc() != null && !mail.getBcc().isEmpty()) {
            helper.setBcc(mail.getBcc().toArray(new String[0]));
        }

        helper.setSubject(mail.getSubject());

        if (StringUtils.hasText(mail.getReplyTo())) {
            helper.setReplyTo(mail.getReplyTo());
        }
    }

    private void setContent(MimeMessageHelper helper, Mail mail) throws MessagingException {
        if (StringUtils.hasText(mail.getHtml())) {
            helper.setText(mail.getText(), mail.getHtml());
        } else if (StringUtils.hasText(mail.getText())) {
            helper.setText(mail.getText());
        }
    }

    private void setHeaders(MimeMessage message, Mail mail) throws MessagingException {
        // Custom headers
        if (mail.getHeaders() != null && !mail.getHeaders().isEmpty()) {
            for (Map.Entry<String, String> header : mail.getHeaders().entrySet()) {
                if (StringUtils.hasText(header.getKey()) && StringUtils.hasText(header.getValue())) {
                    message.setHeader(header.getKey(), header.getValue());
                }
            }
        }

        // Email threading headers
        if (StringUtils.hasText(mail.getMessageId())) {
            message.setHeader("Message-ID", mail.getMessageId());
        }
        if (StringUtils.hasText(mail.getInReplyTo())) {
            message.setHeader("In-Reply-To", mail.getInReplyTo());
        }
        if (mail.getReferences() != null && !mail.getReferences().isEmpty()) {
            String referencesValue = String.join(" ", mail.getReferences());
            message.setHeader("References", referencesValue);
        }
    }

    private void addAttachments(MimeMessageHelper helper, Mail mail) throws MessagingException {
        if (mail.getAttachments() != null && !mail.getAttachments().isEmpty()) {
            for (Mail.Attachment attachment : mail.getAttachments()) {
                if (attachment.getContent() != null && StringUtils.hasText(attachment.getFileName())) {
                    String contentType = StringUtils.hasText(attachment.getContentType())
                            ? attachment.getContentType() : "application/octet-stream";
                    helper.addAttachment(attachment.getFileName(),
                            new ByteArrayDataSource(attachment.getContent(), contentType));
                }
            }
        }
    }
}
