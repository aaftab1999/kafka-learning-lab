#!/usr/bin/env bash
set -euo pipefail

if [[ $# -ne 1 ]]; then
  echo "Usage: scripts/describe-topic.sh <topic>"
  exit 1
fi

docker exec kafka-1 kafka-topics.sh --bootstrap-server localhost:9092 --describe --topic "$1"
