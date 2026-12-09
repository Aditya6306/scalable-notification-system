package notification_service.processor;

import java.time.LocalDateTime;
import java.util.UUID;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailAuthenticationException;
import org.springframework.mail.MailParseException;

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

    @Value("${notification.retry.max-attempts:4}")
    private int maxRetries;
    @Value("${notification.retry.initial-delay-seconds:5}")
    private long initialDelay;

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
                NotificationStatus.PROCESSING, LocalDateTime.now()) == 0) {
            return;
        }
        notification = notificationRepository.findById(notificationId).orElseThrow();

        try {

            NotificationSender sender =
                    senderFactory.getSender(notification.getChannel());

            sender.send(notification);

        } catch (Exception exception) {

            boolean permanent = exception instanceof MailAuthenticationException
                    || exception instanceof MailParseException
                    || exception instanceof IllegalArgumentException;
            if (!permanent && notification.getRetryCount() < maxRetries) {
                long delay = Math.min(3600L, initialDelay * (1L << Math.min(20, notification.getRetryCount())));
                notification.setRetryCount(notification.getRetryCount() + 1);
                notification.setNextRetryAt(LocalDateTime.now().plusSeconds(delay));
                notification.setStatus(NotificationStatus.PENDING);
            } else {
                notification.setStatus(NotificationStatus.FAILED);
                notification.setNextRetryAt(null);
                notification.setDeadLetterPending(true);
            }
            notification.setProcessingStartedAt(null);
            notification.setFailureReason(exception.getClass().getSimpleName());

            notificationRepository.save(notification);

            log.error("Notification failed: {}, error type: {}",
                    notificationId,
                    exception.getClass().getSimpleName());

            return;
        }

        notification.setStatus(NotificationStatus.SENT);
        notification.setSentAt(LocalDateTime.now());
        notification.setNextRetryAt(null);
        notification.setProcessingStartedAt(null);
        notification.setFailureReason(null);
        notification.setDeadLetterPending(false);

        notificationRepository.save(notification);

        log.info("Notification sent: {}", notificationId);
    }
}