package notification_service.service;

import notification_service.dto.request.NotificationRequestDTO;
import notification_service.dto.response.NotificationResponseDTO;

public interface NotificationService {

    NotificationResponseDTO createNotification(
        NotificationRequestDTO request
    );
}