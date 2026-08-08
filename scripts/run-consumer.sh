#!/usr/bin/env bash
set -euo pipefail

mvn -pl consumer-service -am spring-boot:run
