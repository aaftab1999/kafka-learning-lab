#!/usr/bin/env bash
set -euo pipefail

BOOTSTRAP="${BOOTSTRAP:-localhost:19092}"

docker exec kafka-1 kafka-topics.sh --bootstrap-server "$BOOTSTRAP" --list
