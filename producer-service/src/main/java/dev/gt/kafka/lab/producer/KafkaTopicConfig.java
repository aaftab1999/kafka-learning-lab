package dev.gt.kafka.lab.producer;

import dev.gt.kafka.lab.common.KafkaTopics;
import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
class KafkaTopicConfig {
    @Bean
    NewTopic ordersTopic() {
        return TopicBuilder.name(KafkaTopics.ORDERS)
                .partitions(6)
                .replicas(3)
                .config("min.insync.replicas", "2")
                .build();
    }

    @Bean
    NewTopic retryTopic() {
        return TopicBuilder.name(KafkaTopics.ORDERS_RETRY)
                .partitions(6)
                .replicas(3)
                .config("min.insync.replicas", "2")
                .build();
    }

    @Bean
    NewTopic dlqTopic() {
        return TopicBuilder.name(KafkaTopics.ORDERS_DLQ)
                .partitions(6)
                .replicas(3)
                .config("min.insync.replicas", "2")
                .build();
    }

    @Bean
    NewTopic compactedCustomerStateTopic() {
        return TopicBuilder.name(KafkaTopics.COMPACTED_CUSTOMER_STATE)
                .partitions(3)
                .replicas(3)
                .compact()
                .config("min.insync.replicas", "2")
                .build();
    }
}
