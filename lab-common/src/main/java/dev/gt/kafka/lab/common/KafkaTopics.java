package dev.gt.kafka.lab.common;

public final class KafkaTopics {
    public static final String ORDERS = "lab.orders.v1";
    public static final String ORDERS_RETRY = "lab.orders.retry.v1";
    public static final String ORDERS_DLQ = "lab.orders.dlq.v1";
    public static final String INVENTORY_EVENTS = "lab.inventory.events.v1";
    public static final String AUDIT_LOG = "lab.audit.log.v1";
    public static final String COMPACTED_CUSTOMER_STATE = "lab.customer-state.compacted.v1";

    private KafkaTopics() {
    }
}
