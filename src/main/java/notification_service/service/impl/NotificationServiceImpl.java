package notification_service.service.impl;

import java.time.LocalDateTime;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.context.ApplicationEventPublisher;

import notification_service.dto.request.NotificationRequestDTO;
import notification_service.dto.response.NotificationResponseDTO;
import notification_service.entity.Notification;
import notification_service.enums.NotificationStatus;
import notification_service.enums.NotificationChannel;
import notification_service.event.NotificationCreatedEvent;
import notification_service.repository.NotificationRepository;
import notification_service.service.NotificationService;

@Service
@RequiredArgsConstructor
public class NotificationServiceImpl
        implements NotificationService {

    private final NotificationRepository notificationRepository;

    private final ApplicationEventPublisher eventPublisher;

    @Override
    @Transactional
    public NotificationResponseDTO createNotification(
            NotificationRequestDTO request) {

        Notification notification = Notification.builder()
                .recipient(request.getRecipient())
                .channel(request.getChannel())
                .subject(request.getSubject())
                .message(request.getMessage())
                .status(NotificationStatus.PENDING)
                .retryCount(0)
                .createdAt(LocalDateTime.now())
                .build();

        Notification savedNotification =
                notificationRepository.save(notification);

        // Currently only EMAIL supports real delivery.
        if (savedNotification.getChannel()
                == NotificationChannel.EMAIL) {

            eventPublisher.publishEvent(
                    new NotificationCreatedEvent(
                            savedNotification.getId()
                    )
            );
        }

        return NotificationResponseDTO.builder()
                .notificationId(savedNotification.getId())
                .status(savedNotification.getStatus())
                .createdAt(savedNotification.getCreatedAt())
                .build();
    }
}