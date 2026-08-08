package dev.gt.kafka.lab.producer;

import java.util.concurrent.CompletableFuture;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/orders")
class OrderController {
    private final OrderProducer producer;

    OrderController(OrderProducer producer) {
        this.producer = producer;
    }

    @PostMapping
    CompletableFuture<OrderProducer.RecordMetadataView> publish(@RequestBody OrderCommand command) {
        return producer.publish(command);
    }
}
