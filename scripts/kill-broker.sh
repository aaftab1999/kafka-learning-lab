#!/usr/bin/env bash
set -euo pipefail

BROKER="${1:-kafka-1}"
docker stop "$BROKER"
echo "Stopped $BROKER. Use: docker start $BROKER"
