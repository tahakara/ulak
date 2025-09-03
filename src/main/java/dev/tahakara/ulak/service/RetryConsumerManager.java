package dev.tahakara.ulak.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import jakarta.annotation.PreDestroy;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

@Slf4j
@Service
public class RetryConsumerManager {

    private final AtomicBoolean retryConsumerEnabled;
    private final ScheduledExecutorService scheduledExecutor;
    private final int retryConsumeDurationMinutes;

    public RetryConsumerManager(AtomicBoolean retryConsumerEnabled,
                                @Value("${spring.kafka.retry-mail-claster.consumer.retry-duration-minutes}") int retryConsumeDurationMinutes) {
        this.retryConsumerEnabled = retryConsumerEnabled;
        this.retryConsumeDurationMinutes = retryConsumeDurationMinutes;
        this.scheduledExecutor = new ScheduledThreadPoolExecutor(2);
    }

    @Scheduled(fixedRateString = "${spring.kafka.retry-mail-claster.consumer.retry-interval-minutes}000", initialDelay = 5000)
    public void enableRetryConsumer() {
        if (!retryConsumerEnabled.get()) {
            retryConsumerEnabled.set(true);
            log.info("Retry consumer enabled for {} minutes", retryConsumeDurationMinutes);

            // Schedule disable operation
            scheduledExecutor.schedule(() -> {
                retryConsumerEnabled.set(false);
                log.info("Retry consumer disabled after {} minutes", retryConsumeDurationMinutes);
            }, retryConsumeDurationMinutes, TimeUnit.MINUTES);
        }
    }

    public boolean isRetryConsumerEnabled() {
        return retryConsumerEnabled.get();
    }

    @PreDestroy
    public void shutdown() {
        if (scheduledExecutor != null && !scheduledExecutor.isShutdown()) {
            scheduledExecutor.shutdown();
            try {
                if (!scheduledExecutor.awaitTermination(60, TimeUnit.SECONDS)) {
                    scheduledExecutor.shutdownNow();
                }
            } catch (InterruptedException e) {
                scheduledExecutor.shutdownNow();
                Thread.currentThread().interrupt();
            }
        }
    }
}