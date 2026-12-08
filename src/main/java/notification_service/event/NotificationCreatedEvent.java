package notification_service.event;

import java.util.UUID;

public record NotificationCreatedEvent(
        UUID notificationId
) {
}