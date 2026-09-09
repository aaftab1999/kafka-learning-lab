#!/usr/bin/env bash
set -euo pipefail

if [[ -n "${KAFKA_BOOTSTRAP_SERVERS:-}" ]]; then
  if ! command -v kafka-consumer-groups.sh &> /dev/null; then
    echo "Aiven Kafka detected. Install Kafka CLI or use Aiven Console for consumer groups."
    exit 1
  fi

  CONF=$(mktemp)
  cat > "$CONF" <<EOF
security.protocol=${KAFKA_SECURITY_PROTOCOL:-SASL_SSL}
sasl.mechanism=${KAFKA_SASL_MECHANISM:-SCRAM-SHA-256}
sasl.jaas.config=${KAFKA_JAAS_CONFIG:-}
EOF

  kafka-consumer-groups.sh --bootstrap-server "$KAFKA_BOOTSTRAP_SERVERS" --all-groups --describe --command-config "$CONF"
  rm "$CONF"
  exit 0
fi

docker exec kafka-1 kafka-consumer-groups.sh --bootstrap-server localhost:9092 --all-groups --describe
