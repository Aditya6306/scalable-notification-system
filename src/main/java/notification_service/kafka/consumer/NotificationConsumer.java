package notification_service.kafka.consumer;

import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import notification_service.processor.NotificationProcessor;

@Component
@RequiredArgsConstructor
public class NotificationConsumer {
    private final NotificationProcessor processor;

    @KafkaListener(topics = "${notification.kafka.email-topic}")
    public void consume(String notificationId) {
        processor.processNotification(UUID.fromString(notificationId));
    }
}
