package notification_service.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.scheduling.annotation.EnableScheduling;

@Configuration
@EnableScheduling
public class KafkaConfig {
    @Bean
    public NewTopic emailTopic(@Value("${notification.kafka.email-topic}") String topic) {
        return TopicBuilder.name(topic).partitions(3).replicas(1).build();
    }
    @Bean
    public NewTopic emailDeadLetterTopic(@Value("${notification.kafka.dlq-topic:notification.email.dlq}") String topic) {
        return TopicBuilder.name(topic).partitions(3).replicas(1).build();
    }
}
