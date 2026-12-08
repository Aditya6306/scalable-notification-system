package notification_service.dto.response;

import lombok.*;
import java.util.UUID;
import java.time.LocalDateTime;

import notification_service.enums.NotificationStatus;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificationResponseDTO {

    private UUID notificationId;

    private NotificationStatus status;

    private LocalDateTime createdAt;
}