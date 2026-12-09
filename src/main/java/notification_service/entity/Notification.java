package notification_service.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.UUID;

import notification_service.enums.NotificationStatus;
import notification_service.enums.NotificationChannel;

@Entity
@Table(name = "notifications", uniqueConstraints = @UniqueConstraint(name = "uk_tenant_request", columnNames = {"tenant_id","request_key"}), indexes = @Index(name = "idx_notification_due", columnList = "status,next_retry_at"))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private String recipient;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private NotificationChannel channel;

    private String subject;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String message;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private NotificationStatus status;

    private int retryCount;
    @Column(name="tenant_id", length=64)
    private String tenantId;
    @Column(name="request_key", length=128)
    private String requestKey;
    private String requestHash;
    private LocalDateTime scheduledAt;

    private LocalDateTime createdAt;

    private LocalDateTime sentAt;
    private LocalDateTime nextRetryAt;
    private LocalDateTime processingStartedAt;
    private LocalDateTime deadLetterPublishedAt;
    private Boolean deadLetterPending;

    @Column(columnDefinition = "TEXT")
    private String failureReason;
}