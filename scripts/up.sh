#!/usr/bin/env bash
set -euo pipefail

if [[ -n "${KAFKA_BOOTSTRAP_SERVERS:-}" ]]; then
  echo "Kafka is external (Aiven). Starting local services only."
  docker compose up -d postgres prometheus grafana
else
  echo "Kafka is local. Starting full stack."
  docker compose up -d
fi

docker compose ps

echo
if [[ -n "${KAFKA_BOOTSTRAP_SERVERS:-}" ]]; then
  echo "Kafka:        Aiven managed (${KAFKA_BOOTSTRAP_SERVERS})"
else
  echo "Kafka UI:     http://localhost:8080"
fi
echo "Prometheus:   http://localhost:9090"
echo "Grafana:      http://localhost:3000  admin/admin"
