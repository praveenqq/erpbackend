#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/../.." && pwd)"
cd "$ROOT_DIR"

echo "Starting PostgreSQL and Redis..."
docker-compose up -d postgres redis

echo "Waiting for PostgreSQL to become healthy..."
until docker-compose exec -T postgres pg_isready -U "${POSTGRES_USER:-erp_admin}" -d "${POSTGRES_DB:-erp_db}" >/dev/null 2>&1; do
  sleep 2
done

echo "PostgreSQL is ready."
echo "  Host: localhost"
echo "  Port: ${ERP_DB_PORT:-5432}"
echo "  Database: ${POSTGRES_DB:-erp_db}"
echo "  App user: ${ERP_DB_APP_USER:-erp_app}"
echo ""
echo "Run migrations: ./scripts/db/run-migrations.sh"
