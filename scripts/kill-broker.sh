#!/usr/bin/env bash
set -euo pipefail

if [[ -n "${KAFKA_BOOTSTRAP_SERVERS:-}" ]]; then
  echo "kill-broker.sh is for local Kafka only. Aiven manages brokers remotely."
  exit 1
fi

BROKER="${1:-kafka-1}"
docker stop "$BROKER"
echo "Stopped $BROKER. Use: docker start $BROKER"
