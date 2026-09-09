#!/usr/bin/env bash
set -euo pipefail

if [[ $# -ne 1 ]]; then
  echo "Usage: scripts/describe-topic.sh <topic>"
  exit 1
fi

if [[ -n "${KAFKA_BOOTSTRAP_SERVERS:-}" ]]; then
  if ! command -v kafka-topics.sh &> /dev/null; then
    echo "Aiven Kafka detected. Install Kafka CLI or use Aiven Console."
    exit 1
  fi

  CONF=$(mktemp)
  cat > "$CONF" <<EOF
security.protocol=${KAFKA_SECURITY_PROTOCOL:-SASL_SSL}
sasl.mechanism=${KAFKA_SASL_MECHANISM:-SCRAM-SHA-256}
sasl.jaas.config=${KAFKA_JAAS_CONFIG:-}
EOF

  kafka-topics.sh --bootstrap-server "$KAFKA_BOOTSTRAP_SERVERS" --describe --topic "$1" --command-config "$CONF"
  rm "$CONF"
  exit 0
fi

docker exec kafka-1 kafka-topics.sh --bootstrap-server localhost:9092 --describe --topic "$1"
