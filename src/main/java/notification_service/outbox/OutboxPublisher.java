package notification_service.outbox;

import java.util.concurrent.TimeUnit;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class OutboxPublisher {
    private final NotificationOutboxRepository repository;
    private final KafkaTemplate<String, String> kafkaTemplate;

    @Value("${notification.kafka.email-topic}")
    private String topic;

    @Scheduled(fixedDelayString = "${notification.outbox.poll-ms}")
    public void publishPending() {
        for (NotificationOutbox event : repository.findTop20ByPublishedFalseOrderByCreatedAtAsc()) {
            String id = event.getNotificationId().toString();
            try {
                kafkaTemplate.send(topic, id, id).get(35, TimeUnit.SECONDS);
                event.markPublished();
                repository.save(event);
                log.info("Published notification {}", id);
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
                return;
            } catch (Exception ex) {
                log.warn("Outbox publish failed for {}: {}", id, ex.getClass().getSimpleName());
                return;
            }
        }
    }
}
