package dev.gt.kafka.lab.producer;

import dev.gt.kafka.lab.common.KafkaTopics;
import dev.gt.kafka.lab.common.OrderEvent;
import java.util.concurrent.CompletableFuture;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.clients.producer.RecordMetadata;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;

@Service
class OrderProducer {
    private final KafkaTemplate<String, OrderEvent> kafkaTemplate;

    OrderProducer(KafkaTemplate<String, OrderEvent> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    CompletableFuture<RecordMetadataView> publish(OrderCommand command) {
        OrderEvent event = OrderEvent.placed(
                command.orderId(),
                command.customerId(),
                command.sku(),
                command.quantity(),
                command.amount()
        );

        ProducerRecord<String, OrderEvent> record = new ProducerRecord<>(
                KafkaTopics.ORDERS,
                event.orderId(),
                event
        );
        record.headers().add("event-id", event.eventId().toString().getBytes());
        record.headers().add("event-type", event.eventType().getBytes());

        CompletableFuture<SendResult<String, OrderEvent>> send = kafkaTemplate.send(record);
        return send.thenApply(result -> RecordMetadataView.from(result.getRecordMetadata()));
    }

    record RecordMetadataView(String topic, int partition, long offset, long timestamp) {
        static RecordMetadataView from(RecordMetadata metadata) {
            return new RecordMetadataView(
                    metadata.topic(),
                    metadata.partition(),
                    metadata.offset(),
                    metadata.timestamp()
            );
        }
    }
}
