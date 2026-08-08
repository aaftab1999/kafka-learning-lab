#!/usr/bin/env bash
set -euo pipefail

mvn -pl producer-service -am spring-boot:run
