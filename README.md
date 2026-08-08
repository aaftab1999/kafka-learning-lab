# Kafka Learning Laboratory

This is a local Kafka learning lab for senior Java backend interview prep. It is intentionally not a CRUD app: it is a small production-shaped platform that lets you build, observe, break, and recover Kafka systems.

Spring Boot was pinned to `4.1.0`, the latest stable release I verified from Spring's official release announcement and project page on July 23, 2026.

## What Runs Locally

```text
              +-------------------+
curl/order -> | producer-service  | --key=orderId--> lab.orders.v1
              +-------------------+                     |
                                                        v
  +-------------------+  +----------------------+  +------------------+
  | inventory-service |  | notification-service |  | payment-service  |
  +-------------------+  +----------------------+  +------------------+
           |                       |                       |
           +----------- separate consumer groups ----------+
                                   |
                         +------------------+
                         | consumer-service |
                         | manual ack + DLQ |
                         +------------------+

Kafka: 3 brokers, KRaft mode, replication factor 3, min ISR 2
Observability: Kafka UI, Prometheus, Grafana, JMX exporter, Micrometer
Storage: PostgreSQL is available for later outbox/CDC exercises
```

## Start

```bash
scripts/up.sh
mvn -pl producer-service -am spring-boot:run
```

In a second terminal:

```bash
mvn -pl consumer-service -am spring-boot:run
```

Publish an order:

```bash
scripts/produce-order.sh order-1 SKU-1
```

Trigger the poison-message/DLQ path:

```bash
scripts/produce-order.sh order-poison POISON
scripts/describe-topic.sh lab.orders.dlq.v1
```

Useful URLs:

- Kafka UI: http://localhost:8080
- Prometheus: http://localhost:9090
- Grafana: http://localhost:3000, login `admin/admin`

## Learn In Order

Start with [docs/CURRICULUM.md](docs/CURRICULUM.md), then keep [docs/CODE_WALKTHROUGH.md](docs/CODE_WALKTHROUGH.md) beside you while reading the Java and YAML.

Do not rush the phases. Kafka gets confusing when topics, partitions, replication, offsets, retention, idempotence, and transactions blur together. This lab keeps them separate until you can explain each one under interview pressure.
=======
# kafka-learning-lab

