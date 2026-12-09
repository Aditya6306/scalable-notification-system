package notification_service.service.impl;

import java.time.LocalDateTime;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import notification_service.outbox.NotificationOutbox;
import notification_service.outbox.NotificationOutboxRepository;

import notification_service.dto.request.NotificationRequestDTO;
import notification_service.dto.response.NotificationResponseDTO;
import notification_service.entity.Notification;
import notification_service.enums.NotificationStatus;
import notification_service.enums.NotificationChannel;
import notification_service.repository.NotificationRepository;
import notification_service.service.NotificationService;

@Service
@RequiredArgsConstructor
public class NotificationServiceImpl
        implements NotificationService {

    private final NotificationRepository notificationRepository;

    private final NotificationOutboxRepository outboxRepository;

    @Override
    @Transactional
    public NotificationResponseDTO createNotification(
            NotificationRequestDTO request) {

        String tenant = notification_service.security.TenantContext.current();
        if (request.getChannel() != NotificationChannel.EMAIL) throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.BAD_REQUEST, "Only EMAIL is enabled");
        String hash = notification_service.security.TenantContext.hash(java.util.Arrays.asList(request.getRecipient(), request.getChannel(), request.getSubject(), request.getMessage(), request.getScheduledAt()).toString());
        if (request.getRequestKey() != null) {
            var existing = notificationRepository.findByTenantIdAndRequestKey(tenant, request.getRequestKey());
            if (existing.isPresent()) {
                var n = existing.get();
                if (!hash.equals(n.getRequestHash())) throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.CONFLICT, "Request key already used");
                return NotificationResponseDTO.builder().notificationId(n.getId()).status(n.getStatus()).createdAt(n.getCreatedAt()).build();
            }
        }
        Notification notification = Notification.builder()
                .tenantId(tenant)
                .requestKey(request.getRequestKey())
                .requestHash(hash)
                .scheduledAt(request.getScheduledAt())
                .nextRetryAt(request.getScheduledAt())
                .deadLetterPending(false)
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
                == NotificationChannel.EMAIL && request.getScheduledAt() == null) {

            outboxRepository.save(new NotificationOutbox(savedNotification.getId()));
        }

        return NotificationResponseDTO.builder()
                .notificationId(savedNotification.getId())
                .status(savedNotification.getStatus())
                .createdAt(savedNotification.getCreatedAt())
                .build();
    }
}