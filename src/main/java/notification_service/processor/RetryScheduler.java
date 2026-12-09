package notification_service.processor;

import java.time.LocalDateTime;
import java.util.concurrent.TimeUnit;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import notification_service.entity.Notification;
import notification_service.enums.NotificationStatus;
import notification_service.repository.NotificationRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class RetryScheduler {
    private final NotificationRepository repository;
    private final NotificationProcessor processor;
    private final KafkaTemplate<String, String> kafkaTemplate;

    @Value("${notification.kafka.dlq-topic:notification.email.dlq}")
    private String dlqTopic;

    @Scheduled(fixedDelayString = "${notification.recovery.poll-ms:30000}")
    public void recoverStale() {
        int count = repository.recoverStale(NotificationStatus.FAILED, NotificationStatus.PROCESSING, LocalDateTime.now().minusMinutes(10));
        if (count > 0) log.warn("Recovered {} uncertain deliveries for manual review", count);
    }

    @Scheduled(fixedDelayString = "${notification.retry.poll-ms:2000}")
    public void retryDue() {
        for (Notification notification : repository.findTop20ByStatusAndNextRetryAtLessThanEqualOrderByNextRetryAtAsc(
                NotificationStatus.PENDING, LocalDateTime.now())) {
            try {
                processor.processNotification(notification.getId());
            } catch (Exception ex) {
                log.warn("Retry processing failed for {}", notification.getId(), ex);
            }
        }
    }

    @Scheduled(fixedDelayString = "${notification.retry.poll-ms:2000}")
    public void publishDeadLetters() {
        for (Notification notification : repository.findTop20ByStatusAndDeadLetterPendingTrueOrderByCreatedAtAsc(NotificationStatus.FAILED)) {
            String id = notification.getId().toString();
            try {
                kafkaTemplate.send(dlqTopic, id, id).get(65, TimeUnit.SECONDS);
                repository.markDeadLetter(notification.getId(), NotificationStatus.FAILED, LocalDateTime.now());
                log.info("Published dead letter {}", id);
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
                return;
            } catch (Exception ex) {
                log.warn("Dead letter publish failed for {}", id, ex);
                return;
            }
        }
    }
}
