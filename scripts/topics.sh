#!/usr/bin/env bash
set -euo pipefail

if [[ -n "${KAFKA_BOOTSTRAP_SERVERS:-}" ]]; then
  if ! command -v kafka-topics.sh &> /dev/null; then
    echo "Aiven Kafka detected. Install Kafka CLI or use Aiven Console for topic management."
    echo "Bootstrap: $KAFKA_BOOTSTRAP_SERVERS"
    exit 1
  fi

  CONF=$(mktemp)
  cat > "$CONF" <<EOF
security.protocol=${KAFKA_SECURITY_PROTOCOL:-SASL_SSL}
sasl.mechanism=${KAFKA_SASL_MECHANISM:-SCRAM-SHA-256}
sasl.jaas.config=${KAFKA_JAAS_CONFIG:-}
EOF

  kafka-topics.sh --bootstrap-server "$KAFKA_BOOTSTRAP_SERVERS" --list --command-config "$CONF"
  rm "$CONF"
  exit 0
fi

BOOTSTRAP="${BOOTSTRAP:-localhost:19092}"
docker exec kafka-1 kafka-topics.sh --bootstrap-server "$BOOTSTRAP" --list
