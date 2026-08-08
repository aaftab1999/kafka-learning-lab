#!/usr/bin/env bash
set -euo pipefail

ORDER_ID="${1:-order-$(date +%s)}"
SKU="${2:-SKU-1}"

curl -sS -X POST http://localhost:8081/orders \
  -H 'content-type: application/json' \
  -d "{
    \"orderId\": \"${ORDER_ID}\",
    \"customerId\": \"customer-1\",
    \"sku\": \"${SKU}\",
    \"quantity\": 1,
    \"amount\": 99.95
  }"
echo
