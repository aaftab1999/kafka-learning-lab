package dev.gt.kafka.lab.notification;

import dev.gt.kafka.lab.common.KafkaTopics;
import dev.gt.kafka.lab.common.OrderEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
class NotificationConsumer {
    private static final Logger log = LoggerFactory.getLogger(NotificationConsumer.class);

    @KafkaListener(topics = KafkaTopics.ORDERS, groupId = "notification-service")
    void sendConfirmation(OrderEvent event) {
        log.info("Sent confirmation to customer={} for order={}", event.customerId(), event.orderId());
    }
}
