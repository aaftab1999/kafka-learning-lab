#!/usr/bin/env bash
set -euo pipefail

docker exec kafka-1 find /bitnami/kafka/data -maxdepth 2 -type f | sort | head -100
