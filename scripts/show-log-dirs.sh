#!/usr/bin/env bash
set -euo pipefail

if [[ -n "${KAFKA_BOOTSTRAP_SERVERS:-}" ]]; then
  echo "show-log-dirs.sh is for local Kafka only."
  exit 1
fi

docker exec kafka-1 find /bitnami/kafka/data -maxdepth 2 -type f | sort | head -100
