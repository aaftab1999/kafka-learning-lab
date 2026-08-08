#!/usr/bin/env bash
set -euo pipefail

docker exec kafka-1 kafka-consumer-groups.sh --bootstrap-server localhost:9092 --all-groups --describe
