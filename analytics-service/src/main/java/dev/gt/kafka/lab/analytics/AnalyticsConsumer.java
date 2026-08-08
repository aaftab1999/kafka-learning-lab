package dev.gt.kafka.lab.analytics;

import dev.gt.kafka.lab.common.KafkaTopics;
import dev.gt.kafka.lab.common.OrderEvent;
import java.math.BigDecimal;
import java.util.concurrent.atomic.AtomicReference;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
class AnalyticsConsumer {
    private static final Logger log = LoggerFactory.getLogger(AnalyticsConsumer.class);
    private final AtomicReference<BigDecimal> revenue = new AtomicReference<>(BigDecimal.ZERO);

    @KafkaListener(topics = KafkaTopics.ORDERS, groupId = "analytics-service")
    void aggregate(OrderEvent event) {
        BigDecimal updated = revenue.updateAndGet(current -> current.add(event.amount()));
        log.info("Analytics order={} runningRevenue={}", event.orderId(), updated);
    }
}
