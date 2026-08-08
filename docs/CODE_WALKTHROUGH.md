# Code Walkthrough

## Shared Module

`OrderEvent` is a Java 21 record. Records are ideal for event payloads because they are immutable value carriers: once an event happened, consumers should not mutate the fact.

`KafkaTopics` centralizes topic names. In production this prevents producer and consumer modules from silently drifting onto different topic strings.

## Producer Service

`@SpringBootApplication` marks the application entry point. Spring Boot scans the package, creates beans, starts the embedded web server, and auto-configures Kafka support from `application.yml`.

`@Configuration` in `KafkaTopicConfig` declares infrastructure beans. Each `NewTopic` bean tells Spring Kafka's admin client to create a topic if it is missing.

`partitions(6)` creates six independent ordered logs. This gives parallelism while preserving ordering per key.

`replicas(3)` stores each partition on all three brokers. Replication is about broker failure survival, not duplicate consumer delivery.

`min.insync.replicas=2` says at least two replicas must acknowledge writes when the producer uses `acks=all`. This is the durability setting that makes broker-kill exercises meaningful.

`OrderController` exposes HTTP only as a convenient way to create events. REST is not the architecture here; it is the input edge of the Kafka lab.

`OrderProducer` creates a `ProducerRecord` with `topic`, `key`, and `value`. The key is `orderId`, so all events for the same order map to the same partition and keep order.

`RecordMetadata` is returned so you can see the exact topic, partition, offset, and timestamp Kafka assigned. In interviews, this is how you prove a send actually reached the broker log.

Important producer YAML:

- `bootstrap-servers`: the seed brokers the client uses to discover the cluster.
- `key-serializer`: turns the Java key into bytes.
- `value-serializer`: turns the Java event into JSON bytes.
- `acks: all`: the leader waits for in-sync replicas before acknowledging.
- `enable.idempotence: true`: avoids duplicate records from producer retries within a producer session.
- `batch-size`: max bytes batched per partition before sending.
- `linger.ms`: small intentional delay to collect a better batch.
- `compression-type: lz4`: reduces network and disk bytes with low CPU overhead.
- `delivery.timeout.ms`: upper bound for send completion including retries.

## Consumer Service

`ConcurrentKafkaListenerContainerFactory` configures listener containers. A listener container owns the polling loop, heartbeats, deserialization, and commits.

`factory.setConcurrency(3)` starts three consumer threads in the same group. With six partitions, Kafka can assign roughly two partitions to each thread.

`AckMode.MANUAL` means the application decides when an offset is committed. This is how you learn the difference between "record processed" and "offset stored".

`@KafkaListener` subscribes to `lab.orders.v1`. The `groupId` decides whether this consumer shares work with others or receives its own copy of the stream.

The poison-message branch sends bad records to `lab.orders.dlq.v1` and then acknowledges the original. This prevents one bad event from blocking a partition forever.

Important consumer YAML:

- `enable-auto-commit: false`: avoids committing offsets before business processing completes.
- `auto-offset-reset: earliest`: starts from the beginning when a group has no committed offset.
- `session.timeout.ms`: how long the broker waits before considering a consumer dead.
- `heartbeat.interval.ms`: how often the consumer proves it is still alive.
- `max.poll.records`: caps records returned by one poll.

## Domain Services

Inventory, notification, analytics, audit, and payment are separate modules with separate consumer groups. That means each service receives every order event. If you start multiple instances of one service, those instances share the partitions within that service's group.

```text
Topic partitions: P0 P1 P2 P3 P4 P5

inventory-service group with 3 instances:
  instance A -> P0 P3
  instance B -> P1 P4
  instance C -> P2 P5

notification-service group:
  gets its own independent assignment over the same partitions
```
