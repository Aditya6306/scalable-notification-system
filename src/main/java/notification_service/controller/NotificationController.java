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
        if (notificationRepository.retryFailed(id, NotificationStatus.PENDING, NotificationStatus.FAILED, notification_service.security.TenantContext.current(), NotificationChannel.EMAIL, LocalDateTime.now()) == 1) {
            return ResponseEntity.accepted().build();
        }
        return ResponseEntity.status(HttpStatus.CONFLICT).build();
    }

    @GetMapping("/{id}")
    public java.util.Map<String,Object> status(@PathVariable UUID id) {
        var n = notificationRepository.findById(id).filter(v -> notification_service.security.TenantContext.current().equals(v.getTenantId()) || (v.getTenantId() == null && "local".equals(notification_service.security.TenantContext.current()))).orElseThrow(() -> new org.springframework.web.server.ResponseStatusException(HttpStatus.NOT_FOUND));
        java.util.Map<String,Object> result = new java.util.LinkedHashMap<>();
        result.put("notificationId", n.getId());
        result.put("status", n.getStatus());
        result.put("retryCount", n.getRetryCount());
        result.put("nextRetryAt", n.getNextRetryAt());
        return result;
    }

    @PostMapping("/bulk")
    public ResponseEntity<java.util.List<NotificationResponseDTO>> bulk(@RequestBody @Valid java.util.List<@Valid NotificationRequestDTO> requests) {
        if (requests.isEmpty() || requests.size() > 100) throw new org.springframework.web.server.ResponseStatusException(HttpStatus.BAD_REQUEST, "Batch size must be 1-100");
        var result = new java.util.ArrayList<NotificationResponseDTO>();
        for (var request : requests) result.add(notificationService.createNotification(request));
        return ResponseEntity.accepted().body(result);
    }

    @ExceptionHandler(org.springframework.dao.DataIntegrityViolationException.class)
    public ResponseEntity<Void> conflict() { return ResponseEntity.status(HttpStatus.CONFLICT).build(); }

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