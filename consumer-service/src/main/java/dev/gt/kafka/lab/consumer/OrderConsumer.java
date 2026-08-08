package dev.gt.kafka.lab.consumer;

import dev.gt.kafka.lab.common.KafkaTopics;
import dev.gt.kafka.lab.common.OrderEvent;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;

@Component
class OrderConsumer {
    private static final Logger log = LoggerFactory.getLogger(OrderConsumer.class);

    private final KafkaTemplate<String, OrderEvent> kafkaTemplate;

    OrderConsumer(KafkaTemplate<String, OrderEvent> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    @KafkaListener(topics = KafkaTopics.ORDERS, groupId = "consumer-service.manual")
    void consume(ConsumerRecord<String, OrderEvent> record, Acknowledgment acknowledgment) {
        try {
            OrderEvent event = record.value();
            if ("POISON".equalsIgnoreCase(event.sku())) {
                throw new IllegalArgumentException("Intentional poison message for DLQ exercises");
            }
            log.info("Consumed order key={} partition={} offset={} event={}",
                    record.key(), record.partition(), record.offset(), event);
            acknowledgment.acknowledge();
        } catch (RuntimeException ex) {
            log.warn("Sending failed record to DLQ topic={} partition={} offset={}",
                    record.topic(), record.partition(), record.offset(), ex);
            kafkaTemplate.send(KafkaTopics.ORDERS_DLQ, record.key(), record.value());
            acknowledgment.acknowledge();
        }
    }
}
