package notification_service.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import notification_service.enums.NotificationChannel;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificationRequestDTO {

    @NotBlank(message = "Recipient is required")
    private String recipient;

    @NotNull(message = "Notification channel is required")
    private NotificationChannel channel;

    private String subject;

    @NotBlank(message = "Message is required")
    private String message;
    private java.time.LocalDateTime scheduledAt;
    @jakarta.validation.constraints.Size(max=128)
    private String requestKey;
}