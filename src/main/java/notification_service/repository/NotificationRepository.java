package notification_service.repository;

import notification_service.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;
import notification_service.enums.NotificationStatus;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

public interface NotificationRepository
        extends JpaRepository<Notification, UUID> {
    @Transactional
    @Modifying
    @Query("update Notification n set n.status = :next where n.id = :id and n.status = :expected")
    int claim(@Param("id") UUID id, @Param("expected") NotificationStatus expected, @Param("next") NotificationStatus next);
}