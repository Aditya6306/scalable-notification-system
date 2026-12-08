package notification_service.strategy.impl;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import notification_service.entity.Notification;
import notification_service.enums.NotificationChannel;
import notification_service.strategy.NotificationSender;

@Component
@Slf4j
public class PushSender implements NotificationSender {

    @Override
    public void send(Notification notification) {

        log.info("Simulating PUSH delivery for notification: {}",
                notification.getId());
    }

    @Override
    public NotificationChannel getChannel() {
        return NotificationChannel.PUSH;
    }
}