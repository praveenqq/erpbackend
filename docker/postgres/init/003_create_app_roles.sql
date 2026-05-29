-- Application role: limited privileges for Spring Boot runtime (not superuser).
-- Flyway migrations in dev may use the same role; production should use a separate migration user.

DO $$
BEGIN
    IF NOT EXISTS (SELECT FROM pg_catalog.pg_roles WHERE rolname = 'erp_app') THEN
        CREATE ROLE erp_app LOGIN PASSWORD 'erp_app_password';
    END IF;
END
$$;

GRANT CONNECT ON DATABASE erp_db TO erp_app;
GRANT USAGE ON SCHEMA public TO erp_app;
GRANT CREATE ON SCHEMA public TO erp_app;

ALTER DEFAULT PRIVILEGES IN SCHEMA public
    GRANT SELECT, INSERT, UPDATE, DELETE ON TABLES TO erp_app;

ALTER DEFAULT PRIVILEGES IN SCHEMA public
    GRANT USAGE, SELECT ON SEQUENCES TO erp_app;

-- Read-only role for reporting / analytics (optional)
DO $$
BEGIN
    IF NOT EXISTS (SELECT FROM pg_catalog.pg_roles WHERE rolname = 'erp_readonly') THEN
        CREATE ROLE erp_readonly LOGIN PASSWORD 'erp_readonly_password';
    END IF;
END
$$;

GRANT CONNECT ON DATABASE erp_db TO erp_readonly;
GRANT USAGE ON SCHEMA public TO erp_readonly;

ALTER DEFAULT PRIVILEGES IN SCHEMA public
    GRANT SELECT ON TABLES TO erp_readonly;
