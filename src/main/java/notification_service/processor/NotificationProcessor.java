package notification_service.processor;

import java.time.LocalDateTime;
import java.util.UUID;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.stereotype.Service;

import notification_service.entity.Notification;
import notification_service.enums.NotificationChannel;
import notification_service.enums.NotificationStatus;
import notification_service.factory.NotificationSenderFactory;
import notification_service.repository.NotificationRepository;
import notification_service.strategy.NotificationSender;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationProcessor {

    private final NotificationRepository notificationRepository;

    private final NotificationSenderFactory senderFactory;

    public void processNotification(UUID notificationId) {

        Notification notification = notificationRepository
                .findById(notificationId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Notification not found"));

        if (notification.getStatus() != NotificationStatus.PENDING) {
            return;
        }

        // Only EMAIL has a real provider currently.
        if (notification.getChannel() != NotificationChannel.EMAIL) {
            throw new UnsupportedOperationException(
                    "Real delivery is not implemented for this channel");
        }

        if (notificationRepository.claim(notificationId, NotificationStatus.PENDING,
                NotificationStatus.PROCESSING) == 0) {
            return;
        }
        notification.setStatus(NotificationStatus.PROCESSING);

        try {

            NotificationSender sender =
                    senderFactory.getSender(notification.getChannel());

            sender.send(notification);

        } catch (Exception exception) {

            notification.setStatus(NotificationStatus.FAILED);
            notification.setFailureReason(exception.getClass().getSimpleName());

            notificationRepository.save(notification);

            log.error("Notification failed: {}, error type: {}",
                    notificationId,
                    exception.getClass().getSimpleName());

            return;
        }

        notification.setStatus(NotificationStatus.SENT);
        notification.setSentAt(LocalDateTime.now());

        notificationRepository.save(notification);

        log.info("Notification sent: {}", notificationId);
    }
}