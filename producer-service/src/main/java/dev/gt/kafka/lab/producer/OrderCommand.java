package dev.gt.kafka.lab.producer;

import java.math.BigDecimal;

record OrderCommand(String orderId, String customerId, String sku, int quantity, BigDecimal amount) {
}
