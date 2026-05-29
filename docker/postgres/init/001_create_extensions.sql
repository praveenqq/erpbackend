-- Runs on first container start (empty data volume).
-- Requires superuser; executed against POSTGRES_DB (erp_db).

CREATE EXTENSION IF NOT EXISTS "uuid-ossp";
CREATE EXTENSION IF NOT EXISTS "pgcrypto";

COMMENT ON EXTENSION "uuid-ossp" IS 'UUID generation for ERP primary keys';
COMMENT ON EXTENSION "pgcrypto" IS 'Cryptographic helpers for secure identifiers';
