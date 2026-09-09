# Kafka Learning Laboratory

This is a Kafka learning lab for senior Java backend interview prep. It is intentionally not a CRUD app: it is a small production-shaped platform that lets you build, observe, break, and recover Kafka systems.

Spring Boot is pinned to `4.1.0`.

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

Kafka: local (Docker) or Aiven managed
Storage: PostgreSQL is available for later outbox/CDC exercises
```

## Start (Local Kafka)

```bash
scripts/up.sh
```

In a second terminal:

```bash
mvn -pl producer-service -am spring-boot:run
```

In a third terminal:

```bash
mvn -pl consumer-service -am spring-boot:run
```

Publish an order:

```bash
scripts/produce-order.sh order-1 SKU-1
```

Useful URLs:

- Kafka UI: http://localhost:8080
- Prometheus: http://localhost:9090
- Grafana: http://localhost:3000, login `admin/admin`

## Start (Aiven Kafka)

If your machine cannot run 3 local Kafka brokers, use Aiven managed Kafka.

**1. Create an Aiven Kafka service**

- Go to https://console.aiven.io
- Create a new Kafka service (Basic plan is fine for learning)
- Note the **Service URI** (format: `kafka://user:pass@host:port`)

**2. Set environment variables**

Create a `.env` file in the project root or export these in your shell:

```bash
export KAFKA_BOOTSTRAP_SERVERS=<aiven-host>:<aiven-port>
export KAFKA_USER=<aiven-username>
export KAFKA_PASSWORD=<aiven-password>
export KAFKA_SECURITY_PROTOCOL=SASL_SSL
export KAFKA_SASL_MECHANISM=SCRAM-SHA-256
export KAFKA_JAAS_CONFIG="org.apache.kafka.common.security.scram.ScramLoginModule required username=\"${KAFKA_USER}\" password=\"${KAFKA_PASSWORD}\";"
export KAFKA_TOPIC_REPLICAS=1
```

**3. Start local supporting services**

```bash
scripts/up.sh
```

This starts only Postgres, Prometheus, and Grafana (Kafka is on Aiven).

**4. Start the Spring Boot services**

```bash
mvn -pl producer-service -am spring-boot:run
```

Topics with the correct partition and replica counts are auto-created on first run.

**5. Verify connection**

```bash
scripts/topics.sh
```

You should see `lab.orders.v1` and other topics listed.

## Switching Back to Local Kafka

```bash
unset KAFKA_BOOTSTRAP_SERVERS
unset KAFKA_USER
unset KAFKA_PASSWORD
scripts/up.sh
```

## Learn In Order

Start with [docs/CURRICULUM.md](docs/CURRICULUM.md), then keep [docs/CODE_WALKTHROUGH.md](docs/CODE_WALKTHROUGH.md) beside you while reading the Java and YAML.

