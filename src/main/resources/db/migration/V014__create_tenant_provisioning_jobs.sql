-- Tenant workspace provisioning job tracking (idempotent retries)

CREATE TABLE tenant_provisioning_jobs (
    id              UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    tenant_id       UUID NOT NULL REFERENCES tenants(id) ON DELETE CASCADE,
    status          VARCHAR(32) NOT NULL,
    current_step    VARCHAR(64),
    last_error      TEXT,
    attempt_count   INTEGER NOT NULL DEFAULT 0,
    completed_steps JSONB NOT NULL DEFAULT '[]'::jsonb,
    started_at      TIMESTAMP WITH TIME ZONE,
    completed_at    TIMESTAMP WITH TIME ZONE,
    created_at      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now(),
    updated_at      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now(),
    CONSTRAINT uq_tenant_provisioning_jobs_tenant UNIQUE (tenant_id)
);

CREATE INDEX idx_tenant_provisioning_jobs_status ON tenant_provisioning_jobs(status);
CREATE INDEX idx_tenant_provisioning_jobs_created_at ON tenant_provisioning_jobs(created_at);
