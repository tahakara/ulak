package dev.tahakara.ulak.integration;

import dev.tahakara.ulak.service.MailConsumerService;
import dev.tahakara.ulak.config.TestMailConfiguration;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

@SpringBootTest
@ActiveProfiles("test")
@Import(TestMailConfiguration.class)
class MailConsumerServiceIntegrationTest {

    @Autowired
    private MailConsumerService mailConsumerService;

    @Test
    void shouldProcessValidMailRecord() {
        // Given
        String mailJson = """
            {
                "from": "sender@example.com",
                "to": ["recipient@example.com"],
                "subject": "Test Subject",
                "text": "Test content"
            }
            """;

        ConsumerRecord<String, String> record = new ConsumerRecord<>(
                "test-topic", 0, 0L, "test-key", mailJson
        );

        // When & Then
        assertDoesNotThrow(() -> mailConsumerService.listen(record));
    }
}