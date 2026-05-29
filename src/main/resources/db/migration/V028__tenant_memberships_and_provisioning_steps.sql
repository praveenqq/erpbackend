-- Tenant isolation: memberships, scopes, access sessions, provisioning steps, idempotency

CREATE TABLE IF NOT EXISTS user_tenant_memberships (
    id              UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    user_id         UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    tenant_id       UUID NOT NULL REFERENCES tenants(id) ON DELETE CASCADE,
    status          VARCHAR(32) NOT NULL DEFAULT 'ACTIVE',
    is_default      BOOLEAN NOT NULL DEFAULT FALSE,
    joined_at       TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now(),
    created_at      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now(),
    updated_at      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now(),
    CONSTRAINT uq_user_tenant_memberships UNIQUE (user_id, tenant_id)
);

CREATE TABLE IF NOT EXISTS user_company_memberships (
    id              UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    user_id         UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    tenant_id       UUID NOT NULL REFERENCES tenants(id) ON DELETE CASCADE,
    company_id      UUID NOT NULL REFERENCES companies(id) ON DELETE CASCADE,
    status          VARCHAR(32) NOT NULL DEFAULT 'ACTIVE',
    is_default      BOOLEAN NOT NULL DEFAULT FALSE,
    created_at      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now(),
    updated_at      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now(),
    CONSTRAINT uq_user_company_memberships UNIQUE (user_id, tenant_id, company_id)
);

CREATE TABLE IF NOT EXISTS user_branch_scopes (
    id              UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    user_id         UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    tenant_id       UUID NOT NULL REFERENCES tenants(id) ON DELETE CASCADE,
    branch_id       UUID NOT NULL REFERENCES branches(id) ON DELETE CASCADE,
    created_at      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now(),
    CONSTRAINT uq_user_branch_scopes UNIQUE (user_id, tenant_id, branch_id)
);

CREATE TABLE IF NOT EXISTS user_department_scopes (
    id              UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    user_id         UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    tenant_id       UUID NOT NULL REFERENCES tenants(id) ON DELETE CASCADE,
    department_id   UUID NOT NULL REFERENCES departments(id) ON DELETE CASCADE,
    created_at      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now(),
    CONSTRAINT uq_user_department_scopes UNIQUE (user_id, tenant_id, department_id)
);

CREATE TABLE IF NOT EXISTS tenant_access_sessions (
    id              UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    user_id         UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    tenant_id       UUID NOT NULL REFERENCES tenants(id) ON DELETE CASCADE,
    company_id      UUID REFERENCES companies(id) ON DELETE SET NULL,
    session_token   VARCHAR(128) NOT NULL,
    expires_at      TIMESTAMP WITH TIME ZONE NOT NULL,
    created_at      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now(),
    CONSTRAINT uq_tenant_access_sessions_token UNIQUE (session_token)
);

CREATE TABLE IF NOT EXISTS tenant_provisioning_steps (
    id              UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    tenant_id       UUID NOT NULL REFERENCES tenants(id) ON DELETE CASCADE,
    job_id          UUID NOT NULL REFERENCES tenant_provisioning_jobs(id) ON DELETE CASCADE,
    step_code       VARCHAR(64) NOT NULL,
    status          VARCHAR(32) NOT NULL DEFAULT 'NOT_STARTED',
    failure_reason  TEXT,
    started_at      TIMESTAMP WITH TIME ZONE,
    completed_at    TIMESTAMP WITH TIME ZONE,
    created_at      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now(),
    updated_at      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now(),
    CONSTRAINT uq_tenant_provisioning_steps UNIQUE (tenant_id, step_code)
);

CREATE TABLE IF NOT EXISTS tenant_setup_progress (
    id                      UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    tenant_id               UUID NOT NULL REFERENCES tenants(id) ON DELETE CASCADE,
    setup_progress_percent  INTEGER NOT NULL DEFAULT 0,
    completed_steps_json    JSONB NOT NULL DEFAULT '[]'::jsonb,
    pending_steps_json      JSONB NOT NULL DEFAULT '[]'::jsonb,
    blocking_steps_json     JSONB NOT NULL DEFAULT '[]'::jsonb,
    updated_at              TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now(),
    CONSTRAINT uq_tenant_setup_progress_tenant UNIQUE (tenant_id)
);

CREATE TABLE IF NOT EXISTS provisioning_idempotency_keys (
    id              UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    idempotency_key VARCHAR(128) NOT NULL,
    tenant_id       UUID REFERENCES tenants(id) ON DELETE SET NULL,
    request_hash    VARCHAR(128) NOT NULL,
    created_at      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now(),
    CONSTRAINT uq_provisioning_idempotency_keys UNIQUE (idempotency_key)
);

ALTER TABLE outbox_events ADD COLUMN IF NOT EXISTS company_id UUID;
ALTER TABLE outbox_events ADD COLUMN IF NOT EXISTS correlation_id VARCHAR(128);
ALTER TABLE outbox_events ADD COLUMN IF NOT EXISTS created_by UUID;

CREATE INDEX IF NOT EXISTS idx_user_tenant_memberships_user ON user_tenant_memberships(user_id);
CREATE INDEX IF NOT EXISTS idx_user_tenant_memberships_tenant ON user_tenant_memberships(tenant_id);
CREATE INDEX IF NOT EXISTS idx_user_company_memberships_user ON user_company_memberships(user_id, tenant_id);
CREATE INDEX IF NOT EXISTS idx_tenant_provisioning_steps_tenant ON tenant_provisioning_steps(tenant_id, step_code);
CREATE INDEX IF NOT EXISTS idx_tenant_access_sessions_user ON tenant_access_sessions(user_id, expires_at);

-- Backfill memberships from legacy users.tenant_id
INSERT INTO user_tenant_memberships (user_id, tenant_id, status, is_default)
SELECT u.id, u.tenant_id, 'ACTIVE', TRUE
FROM users u
WHERE u.tenant_id IS NOT NULL
ON CONFLICT (user_id, tenant_id) DO NOTHING;
