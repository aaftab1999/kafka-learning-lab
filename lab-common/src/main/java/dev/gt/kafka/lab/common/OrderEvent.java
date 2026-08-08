package dev.gt.kafka.lab.common;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record OrderEvent(
        UUID eventId,
        String orderId,
        String customerId,
        String sku,
        int quantity,
        BigDecimal amount,
        String eventType,
        Instant occurredAt
) {
    public static OrderEvent placed(String orderId, String customerId, String sku, int quantity, BigDecimal amount) {
        return new OrderEvent(
                UUID.randomUUID(),
                orderId,
                customerId,
                sku,
                quantity,
                amount,
                "ORDER_PLACED",
                Instant.now()
        );
    }
}
