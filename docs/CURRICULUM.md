# Kafka Learning Curriculum

Every phase has one rule: explain it, run it, observe it, break it, then answer interview questions before moving on.

## Phase 0: Messaging

Why queues exist: direct synchronous calls couple availability and latency. A queue decouples the producer from the consumer, absorbs bursts, and gives a retry point.

Why Kafka exists: Kafka is a durable distributed commit log. It solves high-throughput event distribution, replay, fan-out to many consumers, and ordered processing per partition.

```text
REST:      service A -> service B now
Queue:     service A -> queue -> one worker later
Kafka:     service A -> durable log -> many groups, replayable later
Polling:   service B repeatedly asks database "anything new?"
```

Kafka vs RabbitMQ: RabbitMQ is message-routing-first; Kafka is log-storage-and-replay-first. RabbitMQ is excellent for task queues and complex routing. Kafka is excellent for event streams, replay, high throughput, and multiple independent consumers.

Kafka vs REST: REST is a request/response contract. Kafka is asynchronous event distribution. Use REST when the caller needs an immediate answer. Use Kafka when the event can be processed independently.

Kafka vs database polling: polling adds database load, latency, and duplicate detection complexity. Kafka gives an append-only stream and consumer offsets.

Kafka vs ActiveMQ: ActiveMQ is a traditional broker. Kafka's partitioned log model gives stronger replay and horizontal throughput characteristics.

When not to use Kafka: tiny systems, request/response workflows, low-volume cron jobs, strict immediate consistency, teams unwilling to operate brokers, or cases where a relational transaction is simpler.

Break exercise: sketch an order checkout flow using REST only, then point out which service failure blocks checkout.

Interview questions: Why does Kafka use logs? When is REST better than Kafka? Why is polling usually a smell?

## Phase 1: Docker, Compose, KRaft, and Disk

Run:

```bash
scripts/up.sh
scripts/show-log-dirs.sh
```

KRaft removes ZooKeeper. Kafka brokers and controllers manage metadata through an internal Raft quorum.

```text
          metadata quorum
   +----------+ +----------+ +----------+
   | broker 1 | | broker 2 | | broker 3 |
   |controller| |controller| |controller|
   +----------+ +----------+ +----------+
        |            |            |
     log dirs     log dirs     log dirs
```

Broker: a Kafka server that stores partitions and serves clients.
Cluster: brokers working together.
Controller: the node role that manages metadata changes such as leaders and partitions.
Metadata: topic names, partition counts, replicas, leaders, ISR, configs.
Logs: partition directories containing segment files, indexes, and metadata.

Break exercise: `docker stop kafka-1`, then open Kafka UI and observe the cluster.

Interview questions: What did ZooKeeper do? What replaces it in KRaft? What files does Kafka write?

## Phase 2: First Cluster

This lab starts three brokers. Broker ids are `1`, `2`, and `3`, configured as `KAFKA_CFG_NODE_ID`.

Startup sequence:

```text
broker process starts
  -> opens log directory
  -> joins controller quorum
  -> loads cluster metadata
  -> starts listeners
  -> accepts client metadata requests
```

Break exercise: stop two brokers and explain why the controller quorum cannot make progress.

Interview questions: Why should production clusters have odd controller counts? What is controller election?

## Phase 3: Topics

Run:

```bash
mvn -pl producer-service -am spring-boot:run
scripts/topics.sh
scripts/describe-topic.sh lab.orders.v1
```

Topic: named stream.
Partition: ordered append-only log inside a topic.
Key: input to Kafka's partitioner.
Hashing: default partition selection hashes the key.
Ordering: guaranteed only within one partition.
Parallelism: max active consumers in a group is bounded by partition count.

```text
lab.orders.v1
  P0: [offset 0][offset 1]
  P1: [offset 0][offset 1]
  P2: [offset 0][offset 1]
```

Break exercise: create a topic with one partition and start three consumers in one group. Explain why two are idle.

Interview questions: Why can replication factor not exceed broker count? Difference between partition and offset?

## Phase 4: Producer

Run:

```bash
scripts/produce-order.sh order-1 SKU-1
scripts/produce-order.sh order-1 SKU-2
scripts/describe-topic.sh lab.orders.v1
```

Producer internals:

```text
send()
 -> serialize key/value
 -> choose partition
 -> append to producer batch
 -> send to partition leader
 -> wait for acks
 -> complete RecordMetadata future
```

Break exercise: set `acks: 0`, kill a broker during sends, and reason about invisible loss.

Interview questions: What does idempotence solve? Why can retries create duplicates without it?

## Phase 5: Consumer

Run:

```bash
scripts/run-consumer.sh
scripts/produce-order.sh order-2 SKU-1
scripts/consumer-groups.sh
```

Consumer internals:

```text
poll -> records -> business logic -> commit offset -> next poll
        heartbeat thread keeps membership alive
```

Offset: consumer position in a partition.
Lag: latest broker offset minus committed/processed consumer offset.
Commit: storing progress in `__consumer_offsets`.
Rebalance: partition ownership changes inside a group.

Break exercise: stop the consumer, produce five records, restart it, and observe replay from the committed offset.

Interview questions: Difference between auto commit and manual commit? Why do heartbeats exist?

## Phase 6: Consumer Groups

Start the domain services in separate terminals:

```bash
mvn -pl inventory-service -am spring-boot:run
mvn -pl notification-service -am spring-boot:run
mvn -pl analytics-service -am spring-boot:run
mvn -pl audit-service -am spring-boot:run
mvn -pl payment-service -am spring-boot:run
```

```text
same topic -> group inventory -> inventory instances share work
same topic -> group payment   -> payment gets its own full stream
same topic -> group audit     -> audit gets its own full stream
```

Break exercise: start a second inventory-service instance on a different port and watch partition assignment change.

Interview questions: Why do consumer groups exist? Difference between fan-out and load sharing?

## Phase 7: Replication

Leader handles reads and writes. Followers replicate. ISR means in-sync replicas that are caught up enough to be eligible for committed writes.

```text
Partition P0
  leader:   broker 1
  follower: broker 2  ISR
  follower: broker 3  ISR
```

Break exercise:

```bash
scripts/kill-broker.sh kafka-1
scripts/describe-topic.sh lab.orders.v1
```

Interview questions: What happens if a leader dies? Difference between ISR and replication factor?

## Phase 8: Fault Tolerance

Crash producer: unsent records may fail; acknowledged records are in Kafka according to `acks`.
Crash consumer: uncommitted processed records may be replayed.
Crash broker: leaders move if ISR has replicas.

Break exercise: produce in a loop, stop one broker, keep producing, restart the broker, and observe ISR recovery.

Interview questions: Difference between failover and rebalance?

## Phase 9: Durability

`acks=0`: producer does not wait. Fastest, least safe.
`acks=1`: leader writes and acknowledges. Follower lag can still lose data if leader dies.
`acks=all`: leader waits for ISR. With `min.insync.replicas=2`, one broker can die without accepting under-replicated writes.

Break exercise: set `min.insync.replicas=3`, stop one broker, then try producing.

Interview questions: Difference between durability and replication?

## Phase 10: Offset Deep Dive

Offsets are stored in `__consumer_offsets`, an internal compacted topic.

Use `seek()` when an application intentionally rewinds or skips. Use `auto.offset.reset` only when no committed offset exists.

Break exercise: create a new group id and watch it start from `earliest`.

Interview questions: What is `latest` reset? Why does changing group id replay?

## Phase 11: Retention

Delete retention removes old log segments by time or size. Kafka is not an infinite database unless disk and retention say so.

Break exercise: create a topic with tiny retention and observe old records disappear.

Interview questions: What happens to a slow consumer after retention deletes unread records?

## Phase 12: Log Compaction

Compaction keeps the latest value per key. Tombstones are null-value records that delete compacted keys after delete retention.

```text
key=c1 value=A
key=c2 value=B
key=c1 value=C
after compaction: c2=B, c1=C
```

Break exercise: write several values for one customer key to `lab.customer-state.compacted.v1`.

Interview questions: Difference between retention and compaction?

## Phase 13: Dead Letter Queue

Run:

```bash
scripts/produce-order.sh order-bad POISON
scripts/describe-topic.sh lab.orders.dlq.v1
```

DLQ exists because one poison message can block a partition. Retry topics separate transient failures from permanently bad events.

Break exercise: comment out the DLQ send and see how a poison message repeats.

Interview questions: When should you not use a DLQ? What metadata should a DLQ record include?

## Phase 14: Ordering

Same key, same partition, ordered. Different keys may go to different partitions and interleave.

Break exercise: send ten events for `order-1` and ten for different order ids, then compare partition placement.

Interview questions: How do you preserve ordering for one aggregate?

## Phase 15: Transactions

Idempotence deduplicates producer retries. Transactions atomically write multiple records and commit consumed offsets for exactly-once stream processing.

Break exercise: design a consume-transform-produce flow where output should not appear if offset commit fails.

Interview questions: Difference between idempotence and transactions? What does `read_committed` do?

## Phase 16: Security

Local certificate plan:

```text
create CA -> create broker certs -> create client certs
enable SSL listener -> enable SASL/SCRAM -> add ACLs
```

Break exercise: deny producer write ACL and verify authorization failure.

Interview questions: Authentication vs authorization? TLS vs SASL?

## Phase 17: Monitoring

Open Kafka UI, Prometheus, and Grafana. Watch consumer lag, request rate, throughput, JVM metrics, broker health, partitions, and disk.

Break exercise: stop a consumer while producing records, then watch lag rise.

Interview questions: Which metrics prove a Kafka app is healthy?

## Phase 18: Performance

Tune one variable at a time: `batch.size`, `linger.ms`, compression, partition count, consumer concurrency, and `max.poll.records`.

Break exercise: send many small messages with `linger.ms=0`, then with `linger.ms=20`, and compare throughput.

Interview questions: Why can too many partitions hurt performance?

## Phase 19: Testing

Use Embedded Kafka for small listener tests. Use Testcontainers for realistic broker behavior, Docker networking, and integration with PostgreSQL.

Break exercise: write a test that proves a poison message lands in DLQ.

Interview questions: Embedded Kafka vs Testcontainers?

## Phase 20: Interview Mode

Explain these without notes:

- Why does Kafka use partitions?
- What happens if a leader dies?
- Why can replication factor not exceed broker count?
- Difference between offset and partition?
- Why do consumer groups exist?
- Difference between durability and replication?
- Difference between ISR and replication?
- Difference between retention and compaction?
- Difference between rebalance and failover?
- Difference between idempotence and transactions?
