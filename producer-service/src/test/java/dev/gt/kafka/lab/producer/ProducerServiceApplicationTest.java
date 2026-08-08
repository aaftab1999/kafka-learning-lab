package dev.gt.kafka.lab.producer;

import static org.assertj.core.api.Assertions.assertThat;

import dev.gt.kafka.lab.common.KafkaTopics;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

@SpringJUnitConfig
@EmbeddedKafka(partitions = 3, topics = KafkaTopics.ORDERS)
class ProducerServiceApplicationTest {
    @Test
    void orderCommandCarriesThePartitioningKey() {
        OrderCommand command = new OrderCommand("order-1", "customer-1", "sku-1", 1, BigDecimal.TEN);
        assertThat(command.orderId()).isEqualTo("order-1");
    }
}
