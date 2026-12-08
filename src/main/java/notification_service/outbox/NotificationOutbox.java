package notification_service.outbox;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.UUID;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "notification_outbox", indexes = @Index(name = "idx_outbox_pending", columnList = "published,created_at"))
@Getter
@NoArgsConstructor
public class NotificationOutbox {
    @Id
    private UUID notificationId;
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
    @Column(nullable = false)
    private boolean published;

    public NotificationOutbox(UUID notificationId) {
        this.notificationId = notificationId;
        this.createdAt = LocalDateTime.now();
    }

    public void markPublished() {
        this.published = true;
    }
}
