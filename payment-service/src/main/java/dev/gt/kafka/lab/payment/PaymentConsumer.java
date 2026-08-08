package dev.gt.kafka.lab.payment;

import dev.gt.kafka.lab.common.KafkaTopics;
import dev.gt.kafka.lab.common.OrderEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
class PaymentConsumer {
    private static final Logger log = LoggerFactory.getLogger(PaymentConsumer.class);

    @KafkaListener(topics = KafkaTopics.ORDERS, groupId = "payment-service")
    void authorizePayment(OrderEvent event) {
        log.info("Authorized amount={} for order={}", event.amount(), event.orderId());
    }
}
