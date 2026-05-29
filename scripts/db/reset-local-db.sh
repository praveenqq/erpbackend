#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/../.." && pwd)"
cd "$ROOT_DIR"

read -r -p "This will DELETE all local PostgreSQL data. Continue? [y/N] " confirm
if [[ "${confirm}" != "y" && "${confirm}" != "Y" ]]; then
  echo "Aborted."
  exit 0
fi

echo "Stopping containers and removing postgres volume..."
docker-compose down -v

echo "Recreating PostgreSQL..."
docker-compose up -d postgres redis

until docker-compose exec -T postgres pg_isready -U "${POSTGRES_USER:-erp_admin}" -d "${POSTGRES_DB:-erp_db}" >/dev/null 2>&1; do
  sleep 2
done

echo "Local database reset complete. Run ./scripts/db/run-migrations.sh"
