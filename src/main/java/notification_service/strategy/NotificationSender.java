package notification_service.strategy;

import notification_service.entity.Notification;
import notification_service.enums.NotificationChannel;

public interface NotificationSender {

    void send(Notification notification);

    NotificationChannel getChannel();
}