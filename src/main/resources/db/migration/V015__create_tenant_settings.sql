-- Per-tenant operational settings (timezone, locale, limits, security policies)

CREATE TABLE tenant_settings (
    id                      UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    tenant_id               UUID NOT NULL REFERENCES tenants(id) ON DELETE CASCADE,
    timezone                VARCHAR(64) NOT NULL DEFAULT 'UTC',
    locale                  VARCHAR(16) NOT NULL DEFAULT 'en-US',
    currency                VARCHAR(8) NOT NULL DEFAULT 'USD',
    date_format             VARCHAR(32) NOT NULL DEFAULT 'yyyy-MM-dd',
    fiscal_year_start_month INTEGER NOT NULL DEFAULT 1,
    week_start_day          INTEGER NOT NULL DEFAULT 1,
    working_days_default    VARCHAR(32) NOT NULL DEFAULT 'MON-FRI',
    password_policy         JSONB NOT NULL DEFAULT '{}'::jsonb,
    session_policy          JSONB NOT NULL DEFAULT '{}'::jsonb,
    allowed_domains         JSONB NOT NULL DEFAULT '[]'::jsonb,
    file_storage_quota_mb   BIGINT NOT NULL DEFAULT 1024,
    user_limit              INTEGER NOT NULL DEFAULT 50,
    branch_limit            INTEGER NOT NULL DEFAULT 5,
    company_limit           INTEGER NOT NULL DEFAULT 1,
    mfa_required            BOOLEAN NOT NULL DEFAULT FALSE,
    sso_config              JSONB NOT NULL DEFAULT '{}'::jsonb,
    created_at              TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now(),
    updated_at              TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now(),
    CONSTRAINT uq_tenant_settings_tenant UNIQUE (tenant_id)
);

CREATE INDEX idx_tenant_settings_tenant_id ON tenant_settings(tenant_id);
