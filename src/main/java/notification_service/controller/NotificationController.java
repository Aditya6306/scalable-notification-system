package notification_service.controller;

import jakarta.validation.Valid;
import java.util.UUID;
import java.time.LocalDateTime;
import notification_service.repository.NotificationRepository;
import notification_service.enums.NotificationStatus;
import notification_service.enums.NotificationChannel;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import notification_service.dto.request.NotificationRequestDTO;
import notification_service.dto.response.NotificationResponseDTO;
import notification_service.service.NotificationService;

@RestController
@RequestMapping("/api/v1/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    private final NotificationRepository notificationRepository;

    @PostMapping("/{id}/retry")
    public ResponseEntity<Void> retry(@PathVariable UUID id) {
        if (notificationRepository.retryFailed(id, NotificationStatus.PENDING, NotificationStatus.FAILED, NotificationChannel.EMAIL, LocalDateTime.now()) == 1) {
            return ResponseEntity.accepted().build();
        }
        return ResponseEntity.status(HttpStatus.CONFLICT).build();
    }

    @PostMapping
    public ResponseEntity<NotificationResponseDTO> createNotification(
            @Valid @RequestBody NotificationRequestDTO request) {

        NotificationResponseDTO response =
                notificationService.createNotification(request);

        return ResponseEntity
                .status(HttpStatus.ACCEPTED)
                .body(response);
    }
}