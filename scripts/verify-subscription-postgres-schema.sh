#!/usr/bin/env bash
# Verifies subscription Flyway migrations against PostgreSQL (requires Docker).
set -euo pipefail

CONTAINER_NAME="${CONTAINER_NAME:-erp-subscription-pg-verify}"
PG_PORT="${PG_PORT:-55433}"
PG_USER="${PG_USER:-erp}"
PG_PASSWORD="${PG_PASSWORD:-erp}"
PG_DB="${PG_DB:-erp}"

cleanup() {
  docker rm -f "$CONTAINER_NAME" >/dev/null 2>&1 || true
}

trap cleanup EXIT

cleanup
docker run -d --name "$CONTAINER_NAME" \
  -e POSTGRES_USER="$PG_USER" \
  -e POSTGRES_PASSWORD="$PG_PASSWORD" \
  -e POSTGRES_DB="$PG_DB" \
  -p "$PG_PORT:5432" \
  postgres:16-alpine >/dev/null

echo "Waiting for PostgreSQL..."
for i in $(seq 1 30); do
  if docker exec "$CONTAINER_NAME" pg_isready -U "$PG_USER" -d "$PG_DB" >/dev/null 2>&1; then
    break
  fi
  sleep 1
done

cd "$(dirname "$0")/../"

mvn -q flyway:migrate \
  -Dflyway.url="jdbc:postgresql://localhost:${PG_PORT}/${PG_DB}" \
  -Dflyway.user="$PG_USER" \
  -Dflyway.password="$PG_PASSWORD"

echo "Checking subscription tables..."
for table in subscriptions subscription_items subscription_addons subscription_limits \
  subscription_events tenant_usage_counters payment_webhook_events subscription_invoices; do
  docker exec "$CONTAINER_NAME" psql -U "$PG_USER" -d "$PG_DB" -c \
    "SELECT COUNT(*) AS cols FROM information_schema.columns WHERE table_name = '${table}';"
done

echo "Checking subscription indexes..."
docker exec "$CONTAINER_NAME" psql -U "$PG_USER" -d "$PG_DB" -c \
  "SELECT indexname FROM pg_indexes WHERE tablename IN ('subscriptions','subscription_items','tenant_usage_counters') ORDER BY 1;"

echo "Subscription schema verification completed successfully."
