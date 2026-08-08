package dev.gt.kafka.lab.inventory;

import dev.gt.kafka.lab.common.KafkaTopics;
import dev.gt.kafka.lab.common.OrderEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
class InventoryConsumer {
    private static final Logger log = LoggerFactory.getLogger(InventoryConsumer.class);

    @KafkaListener(topics = KafkaTopics.ORDERS, groupId = "inventory-service")
    void reserveStock(OrderEvent event) {
        log.info("Reserved sku={} quantity={} for order={}", event.sku(), event.quantity(), event.orderId());
    }
}
