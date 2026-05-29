#!/usr/bin/env bash
# Verifies tenant Flyway migrations against PostgreSQL (requires Docker).
set -euo pipefail

CONTAINER_NAME="${CONTAINER_NAME:-erp-tenant-pg-verify}"
PG_PORT="${PG_PORT:-55432}"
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

echo "Checking tenants table columns..."
docker exec "$CONTAINER_NAME" psql -U "$PG_USER" -d "$PG_DB" -c \
  "SELECT column_name FROM information_schema.columns WHERE table_name = 'tenants' ORDER BY 1;"

echo "Checking tenants indexes..."
docker exec "$CONTAINER_NAME" psql -U "$PG_USER" -d "$PG_DB" -c \
  "SELECT indexname FROM pg_indexes WHERE tablename = 'tenants' ORDER BY 1;"

echo "Tenant schema verification completed successfully."
