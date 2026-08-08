package dev.gt.kafka.lab.audit;

import dev.gt.kafka.lab.common.KafkaTopics;
import dev.gt.kafka.lab.common.OrderEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
class AuditConsumer {
    private static final Logger log = LoggerFactory.getLogger(AuditConsumer.class);

    @KafkaListener(topics = KafkaTopics.ORDERS, groupId = "audit-service")
    void audit(OrderEvent event) {
        log.info("Audit eventId={} order={} type={} occurredAt={}",
                event.eventId(), event.orderId(), event.eventType(), event.occurredAt());
    }
}
