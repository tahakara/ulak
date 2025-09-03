package dev.tahakara.ulak.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.header.internals.RecordHeader;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class KafkaRetryHeaderService {

    private final ObjectMapper objectMapper;
    private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public int getRetryCountFromHeaders(ConsumerRecord<String, String> record) {
        try {
            if (record.headers().lastHeader("retry-count") != null) {
                return Integer.parseInt(
                        new String(record.headers().lastHeader("retry-count").value(), StandardCharsets.UTF_8)
                );
            }
        } catch (Exception e) {
            log.warn("Failed to parse retry count from headers: {}", e.getMessage());
        }
        return 0;
    }

    public List<Map<String, Object>> getRetryReasonsFromHeaders(ConsumerRecord<String, String> record) {
        try {
            if (record.headers().lastHeader("retry-reasons") != null) {
                String reasonsJson = new String(
                        record.headers().lastHeader("retry-reasons").value(), StandardCharsets.UTF_8
                );
                return objectMapper.readValue(reasonsJson, new TypeReference<List<Map<String, Object>>>(){});
            }
        } catch (Exception e) {
            log.warn("Failed to parse retry reasons from headers: {}", e.getMessage());
        }
        return new ArrayList<>();
    }

    public void addRetryHeaders(ProducerRecord<String, String> record, int retryCount,
                                List<Map<String, Object>> retryReasons) {
        record.headers().add(new RecordHeader("retry-count",
                Integer.toString(retryCount).getBytes(StandardCharsets.UTF_8)));

        try {
            record.headers().add(new RecordHeader("retry-reasons",
                    objectMapper.writeValueAsBytes(retryReasons)));
        } catch (Exception ex) {
            log.error("Failed to serialize retry reasons: {}", ex.getMessage());
            String fallbackReason = String.format("[{\"attempt\":%d,\"error\":\"serialization error\",\"timestamp\":\"%s\"}]",
                    retryCount, LocalDateTime.now().format(dateFormatter));
            record.headers().add(new RecordHeader("retry-reasons",
                    fallbackReason.getBytes(StandardCharsets.UTF_8)));
        }
    }

    public Map<String, Object> createRetryInfo(int retryCount, String errorMessage, String topic) {
        Map<String, Object> retryInfo = new HashMap<>();
        retryInfo.put("attempt", retryCount);
        retryInfo.put("error", errorMessage);
        retryInfo.put("timestamp", LocalDateTime.now().format(dateFormatter));
        retryInfo.put("topic", topic);
        return retryInfo;
    }
}