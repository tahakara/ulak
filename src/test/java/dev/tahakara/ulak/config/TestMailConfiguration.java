package dev.tahakara.ulak.config;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.mail.javamail.JavaMailSender;

import static org.mockito.Mockito.mock;

@TestConfiguration
public class TestMailConfiguration {

    @Bean
    @Primary
    public JavaMailSender testJavaMailSender() {
        return mock(JavaMailSender.class);
    }

    @Bean
    @Primary
    public KafkaTemplate<String, String> testKafkaTemplate() {
        return mock(KafkaTemplate.class);
    }
}