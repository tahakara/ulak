package dev.tahakara.ulak.service;

import dev.tahakara.ulak.service.KafkaRetryHeaderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.header.internals.RecordHeader;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class KafkaMessageSenderService {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final KafkaRetryHeaderService retryHeaderService;
    private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Value("${spring.kafka.retry-mail-claster.topic}")
    private String retryTopic;

    @Value("${spring.kafka.dead-letter-mail-claster.topic}")
    private String deadLetterTopic;

    public void sendToRetryTopic(ConsumerRecord<String, String> record, int retryCount,
                                 List<Map<String, Object>> retryReasons) {
        try {
            ProducerRecord<String, String> retryRecord = new ProducerRecord<>(
                    retryTopic, record.key(), record.value()
            );

            retryHeaderService.addRetryHeaders(retryRecord, retryCount, retryReasons);

            kafkaTemplate.send(retryRecord);
            log.info("Message sent to retry topic (attempt {}): {}", retryCount, record.key());

        } catch (Exception e) {
            log.error("Failed to send message to retry topic: {}", e.getMessage(), e);
        }
    }

    public void sendToDeadLetterTopic(ConsumerRecord<String, String> record, int retryCount,
                                      List<Map<String, Object>> retryReasons) {
        try {
            ProducerRecord<String, String> dlRecord = new ProducerRecord<>(
                    deadLetterTopic, record.key(), record.value()
            );

            retryHeaderService.addRetryHeaders(dlRecord, retryCount, retryReasons);
            dlRecord.headers().add(new RecordHeader("final-failure-timestamp",
                    LocalDateTime.now().format(dateFormatter).getBytes(StandardCharsets.UTF_8)));

            kafkaTemplate.send(dlRecord);
            log.error("Message sent to dead letter topic after {} attempts - Key: {}", retryCount, record.key());

        } catch (Exception e) {
            log.error("Failed to send message to dead letter topic: {}", e.getMessage(), e);
        }
    }
}