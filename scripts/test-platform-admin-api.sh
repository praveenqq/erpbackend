#!/usr/bin/env bash
set -euo pipefail
TOKEN=$(curl -s -X POST "http://localhost:8180/realms/erp/protocol/openid-connect/token" \
  -H "Content-Type: application/x-www-form-urlencoded" \
  -d "grant_type=password" \
  -d "client_id=erp-frontend" \
  -d "username=platform-admin@genex.io" \
  -d "password=PlatformAdmin1!" | python3 -c "import sys,json; print(json.load(sys.stdin)['access_token'])")

TENANT="00000000-0000-4000-8000-000000000001"
AUTH="Authorization: Bearer $TOKEN"

echo "=== GET /v1/me/session ==="
curl -s -w "\nHTTP:%{http_code}\n" -H "$AUTH" "http://127.0.0.1:8080/api/v1/me/session" | head -c 800
echo

echo "=== GET /v1/me/navigation ==="
curl -s -w "\nHTTP:%{http_code}\n" -H "$AUTH" -H "X-Tenant-Id: $TENANT" "http://127.0.0.1:8080/api/v1/me/navigation" | head -c 400
echo

echo "=== GET /v1/platform/tenants ==="
curl -s -w "\nHTTP:%{http_code}\n" -H "$AUTH" -H "X-Tenant-Id: $TENANT" "http://127.0.0.1:8080/api/v1/platform/tenants?page=0&size=2" | head -c 400
echo

echo "=== GET /v1/super-admin/dashboard ==="
curl -s -w "\nHTTP:%{http_code}\n" -H "$AUTH" -H "X-Tenant-Id: $TENANT" "http://127.0.0.1:8080/api/v1/super-admin/dashboard" | head -c 400
echo
