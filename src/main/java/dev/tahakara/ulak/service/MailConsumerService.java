package dev.tahakara.ulak.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import dev.tahakara.ulak.model.Mail;
import dev.tahakara.ulak.validator.MailValidator;
import jakarta.mail.MessagingException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class MailConsumerService {

    private final ObjectMapper objectMapper;
    private final MailValidator mailValidator;
    private final dev.tahakara.ulak.service.MailSenderService mailSenderService;
    private final dev.tahakara.ulak.service.KafkaRetryHeaderService retryHeaderService;
    private final dev.tahakara.ulak.service.KafkaMessageSenderService kafkaMessageSenderService;
    private final RetryConsumerManager retryConsumerManager;

    @Value("${spring.kafka.retry-mail-claster.consumer.max-retries}")
    private int maxRetries;

    @KafkaListener(
            topics = "${spring.kafka.main-mail-claster.topic}",
            groupId = "${spring.kafka.main-mail-claster.consumer.group-id}",
            concurrency = "${spring.kafka.main-mail-claster.consumer.concurrency}"
    )
    public void listen(ConsumerRecord<String, String> record) {
        log.info("Processing email from main topic - Key: {}, Partition: {}, Offset: {}",
                record.key(), record.partition(), record.offset());
        processRecord(record, false);
    }

    @KafkaListener(
            topics = "${spring.kafka.retry-mail-claster.topic}",
            groupId = "${spring.kafka.retry-mail-claster.consumer.group-id}",
            concurrency = "${spring.kafka.retry-mail-claster.consumer.concurrency}"
    )
    public void listenRetry(ConsumerRecord<String, String> record) {
        if (retryConsumerManager.isRetryConsumerEnabled()) {
            log.info("Processing email from retry topic - Key: {}, Partition: {}, Offset: {}",
                    record.key(), record.partition(), record.offset());
            processRecord(record, true);
        } else {
            log.debug("Retry consumer is disabled, skipping message with key: {}", record.key());
        }
    }

    @KafkaListener(
            topics = "${spring.kafka.dead-letter-mail-claster.topic}",
            groupId = "${spring.kafka.dead-letter-mail-claster.consumer.group-id}"
    )
    public void listenDeadLetter(ConsumerRecord<String, String> record) {
        log.error("Message sent to dead letter topic - Key: {}, Partition: {}, Offset: {}",
                record.key(), record.partition(), record.offset());

        try {
            int retryCount = retryHeaderService.getRetryCountFromHeaders(record);
            List<Map<String, Object>> retryReasons = retryHeaderService.getRetryReasonsFromHeaders(record);

            log.error("Dead letter message details - Key: {}, Retry Count: {}, Reasons: {}",
                    record.key(), retryCount, retryReasons);
        } catch (Exception e) {
            log.error("Error processing dead letter message: {}", e.getMessage());
        }
    }

    private void processRecord(ConsumerRecord<String, String> record, boolean isRetry) {
        int retryCount = retryHeaderService.getRetryCountFromHeaders(record);
        List<Map<String, Object>> retryReasons = retryHeaderService.getRetryReasonsFromHeaders(record);

        try {
            Mail mail = parseMailFromRecord(record);
            mailValidator.validateMail(mail);
            mailSenderService.sendMail(mail);

            log.info("Email sent successfully - Key: {}, To: {}, Subject: {}, MessageId: {}",
                    record.key(), mail.getTo(), mail.getSubject(), mail.getMessageId());

        } catch (JsonProcessingException e) {
            handleProcessingError(record, retryCount, retryReasons, isRetry,
                    "JSON parsing error: " + e.getMessage());
        } catch (MessagingException e) {
            handleProcessingError(record, retryCount, retryReasons, isRetry,
                    "Email sending error: " + e.getMessage());
        } catch (IllegalArgumentException e) {
            handleProcessingError(record, retryCount, retryReasons, isRetry,
                    "Validation error: " + e.getMessage());
        } catch (Exception e) {
            handleProcessingError(record, retryCount, retryReasons, isRetry,
                    "Unexpected error: " + e.getMessage());
        }
    }

    private Mail parseMailFromRecord(ConsumerRecord<String, String> record) throws JsonProcessingException {
        try {
            return objectMapper.readValue(record.value(), Mail.class);
        } catch (JsonProcessingException e) {
            log.error("Failed to parse mail JSON for key: {}, content: {}", record.key(), record.value());
            throw e;
        }
    }

    private void handleProcessingError(ConsumerRecord<String, String> record, int retryCount,
                                       List<Map<String, Object>> retryReasons, boolean isRetry,
                                       String errorMessage) {
        retryCount++;
        Map<String, Object> retryInfo = retryHeaderService.createRetryInfo(retryCount, errorMessage, record.topic());
        retryReasons.add(retryInfo);

        log.warn("Processing failed for key: {} (attempt {}): {}", record.key(), retryCount, errorMessage);

        if (isRetry && retryCount >= maxRetries) {
            kafkaMessageSenderService.sendToDeadLetterTopic(record, retryCount, retryReasons);
        } else {
            kafkaMessageSenderService.sendToRetryTopic(record, retryCount, retryReasons);
        }
    }
}