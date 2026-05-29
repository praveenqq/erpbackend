-- Database erp_db is created by POSTGRES_DB in docker-compose.
-- This script configures database-level defaults for the SaaS ERP.

COMMENT ON DATABASE erp_db IS 'ERP SaaS shared database (shared schema, tenant_id isolation)';

-- Ensure public schema exists and is the default search path
CREATE SCHEMA IF NOT EXISTS public;
GRANT ALL ON SCHEMA public TO CURRENT_USER;
