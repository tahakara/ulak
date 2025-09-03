package dev.tahakara.ulak;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.context.TestPropertySource;

@SpringBootTest(classes = UlakApplication.class)
@TestPropertySource(locations = "classpath:application-test.properties")
class UlakApplicationTests {

    @MockBean
    private JavaMailSender javaMailSender;

    @MockBean
    private KafkaTemplate<String, String> kafkaTemplate;

    @Test
    void contextLoads() {
        // Spring context başarıyla yüklenirse test geçer
    }
}