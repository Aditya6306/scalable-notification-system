package notification_service.repository;

import notification_service.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;
import java.util.List;
import java.time.LocalDateTime;
import notification_service.enums.NotificationStatus;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

public interface NotificationRepository
        extends JpaRepository<Notification, UUID> {
    @Transactional
    @Modifying
    @Query("update Notification n set n.status = :next, n.processingStartedAt = :now where n.id = :id and n.status = :expected and (n.nextRetryAt is null or n.nextRetryAt <= :now) and (n.scheduledAt is null or n.scheduledAt <= :now)")
    int claim(@Param("id") UUID id, @Param("expected") NotificationStatus expected, @Param("next") NotificationStatus next, @Param("now") LocalDateTime now);
    List<Notification> findTop20ByStatusAndNextRetryAtLessThanEqualOrderByNextRetryAtAsc(NotificationStatus status, LocalDateTime now);
    List<Notification> findTop20ByStatusAndDeadLetterPendingTrueOrderByCreatedAtAsc(NotificationStatus status);
    @Transactional
    @Modifying
    @Query("update Notification n set n.deadLetterPending = false, n.deadLetterPublishedAt = :now where n.id = :id and n.status = :status and n.deadLetterPending = true")
    int markDeadLetter(@Param("id") UUID id, @Param("status") NotificationStatus status, @Param("now") LocalDateTime now);
    @Transactional
    @Modifying
    @Query("update Notification n set n.status = :pending, n.retryCount = 0, n.nextRetryAt = :now, n.failureReason = null, n.processingStartedAt = null, n.deadLetterPending = false, n.deadLetterPublishedAt = null where n.id = :id and n.status = :failed and (n.deadLetterPending = false or n.deadLetterPending is null) and (n.tenantId = :tenant or (n.tenantId is null and :tenant = 'local')) and n.channel = :channel")
    int retryFailed(@Param("id") UUID id, @Param("pending") NotificationStatus pending, @Param("failed") NotificationStatus failed, @Param("tenant") String tenant, @Param("channel") notification_service.enums.NotificationChannel channel, @Param("now") LocalDateTime now);
    java.util.Optional<Notification> findByTenantIdAndRequestKey(String tenantId, String requestKey);
    @Transactional
    @Modifying
    @Query("update Notification n set n.status = :failed, n.deadLetterPending = true, n.failureReason = 'Uncertain delivery after worker timeout', n.processingStartedAt = null, n.nextRetryAt = null where n.status = :processing and (n.processingStartedAt is null or n.processingStartedAt < :cutoff)")
    int recoverStale(@Param("failed") NotificationStatus failed, @Param("processing") NotificationStatus processing, @Param("cutoff") LocalDateTime cutoff);
}
