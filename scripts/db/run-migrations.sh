#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/../.." && pwd)"
cd "$ROOT_DIR"

DB_URL="${SPRING_DATASOURCE_URL:-jdbc:postgresql://localhost:5432/erp_db}"
DB_USER="${SPRING_DATASOURCE_USERNAME:-erp_app}"
DB_PASSWORD="${SPRING_DATASOURCE_PASSWORD:-erp_app_password}"

echo "Running Flyway migrations..."
echo "  URL: ${DB_URL}"
echo "  User: ${DB_USER}"

mvn -q flyway:migrate \
  -Dflyway.url="${DB_URL}" \
  -Dflyway.user="${DB_USER}" \
  -Dflyway.password="${DB_PASSWORD}" \
  -Dflyway.locations=filesystem:src/main/resources/db/migration

echo "Migrations applied successfully."
