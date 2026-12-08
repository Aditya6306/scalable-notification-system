package notification_service.factory;

import java.util.List;
import java.util.Map;
import java.util.EnumMap;

import org.springframework.stereotype.Component;

import notification_service.enums.NotificationChannel;
import notification_service.strategy.NotificationSender;

@Component
public class NotificationSenderFactory {

    private final Map<NotificationChannel, NotificationSender> senders;

    public NotificationSenderFactory(
            List<NotificationSender> notificationSenders) {

        senders = new EnumMap<>(NotificationChannel.class);

        for (NotificationSender sender : notificationSenders) {

            if (senders.putIfAbsent(sender.getChannel(), sender) != null) {
                throw new IllegalStateException(
                        "Duplicate sender for: " + sender.getChannel());
            }
        }
    }

    public NotificationSender getSender(NotificationChannel channel) {

        NotificationSender sender = senders.get(channel);

        if (sender == null) {
            throw new IllegalArgumentException(
                    "Unsupported notification channel: " + channel);
        }

        return sender;
    }
}