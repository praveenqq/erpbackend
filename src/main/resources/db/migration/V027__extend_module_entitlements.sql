-- NetSuite-level module entitlement layer extensions

ALTER TABLE tenant_module_entitlements ADD COLUMN IF NOT EXISTS company_id UUID;
ALTER TABLE tenant_module_entitlements ADD COLUMN IF NOT EXISTS access_mode VARCHAR(32) NOT NULL DEFAULT 'FULL_ACCESS';
ALTER TABLE tenant_module_entitlements ADD COLUMN IF NOT EXISTS source VARCHAR(32) NOT NULL DEFAULT 'PLAN';
ALTER TABLE tenant_module_entitlements ADD COLUMN IF NOT EXISTS starts_at TIMESTAMP WITH TIME ZONE;
ALTER TABLE tenant_module_entitlements ADD COLUMN IF NOT EXISTS ends_at TIMESTAMP WITH TIME ZONE;
ALTER TABLE tenant_module_entitlements ADD COLUMN IF NOT EXISTS grace_until TIMESTAMP WITH TIME ZONE;
ALTER TABLE tenant_module_entitlements ADD COLUMN IF NOT EXISTS enabled_by UUID;
ALTER TABLE tenant_module_entitlements ADD COLUMN IF NOT EXISTS disabled_by UUID;
ALTER TABLE tenant_module_entitlements ADD COLUMN IF NOT EXISTS reason TEXT;
ALTER TABLE tenant_module_entitlements ADD COLUMN IF NOT EXISTS metadata JSONB NOT NULL DEFAULT '{}'::jsonb;
ALTER TABLE tenant_module_entitlements ADD COLUMN IF NOT EXISTS entitlement_version BIGINT NOT NULL DEFAULT 0;
ALTER TABLE tenant_module_entitlements ADD COLUMN IF NOT EXISTS last_used_at TIMESTAMP WITH TIME ZONE;

CREATE TABLE IF NOT EXISTS module_dependencies (
    id                      UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    module_code             VARCHAR(64) NOT NULL,
    depends_on_module_code  VARCHAR(64) NOT NULL,
    dependency_type         VARCHAR(32) NOT NULL DEFAULT 'REQUIRED',
    created_at              TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now(),
    CONSTRAINT uq_module_dependencies UNIQUE (module_code, depends_on_module_code)
);

CREATE TABLE IF NOT EXISTS tenant_feature_entitlements (
    id              UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    tenant_id       UUID NOT NULL REFERENCES tenants(id) ON DELETE CASCADE,
    module_code     VARCHAR(64) NOT NULL,
    feature_code    VARCHAR(128) NOT NULL,
    status          VARCHAR(32) NOT NULL DEFAULT 'ENABLED',
    starts_at       TIMESTAMP WITH TIME ZONE,
    ends_at         TIMESTAMP WITH TIME ZONE,
    source          VARCHAR(32) NOT NULL DEFAULT 'PLAN',
    created_at      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now(),
    updated_at      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now(),
    CONSTRAINT uq_tenant_feature_entitlements UNIQUE (tenant_id, module_code, feature_code)
);

CREATE TABLE IF NOT EXISTS tenant_entitlement_overrides (
    id              UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    tenant_id       UUID NOT NULL REFERENCES tenants(id) ON DELETE CASCADE,
    module_code     VARCHAR(64),
    feature_code    VARCHAR(128),
    override_type   VARCHAR(32) NOT NULL,
    status          VARCHAR(32) NOT NULL,
    reason          TEXT,
    created_by      UUID,
    expires_at      TIMESTAMP WITH TIME ZONE,
    created_at      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now(),
    updated_at      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS tenant_plan_snapshots (
    id                  UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    tenant_id           UUID NOT NULL REFERENCES tenants(id) ON DELETE CASCADE,
    subscription_id     UUID REFERENCES subscriptions(id) ON DELETE SET NULL,
    plan_id             UUID NOT NULL,
    plan_version_id     UUID,
    plan_code           VARCHAR(64) NOT NULL,
    modules_json        JSONB NOT NULL DEFAULT '[]'::jsonb,
    limits_json         JSONB NOT NULL DEFAULT '{}'::jsonb,
    captured_at         TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS entitlement_audit_logs (
    id              UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    tenant_id       UUID NOT NULL REFERENCES tenants(id) ON DELETE CASCADE,
    module_code     VARCHAR(64),
    feature_code    VARCHAR(128),
    action          VARCHAR(64) NOT NULL,
    old_status      VARCHAR(32),
    new_status      VARCHAR(32),
    old_value       JSONB,
    new_value       JSONB,
    change_source   VARCHAR(32),
    changed_by      UUID,
    reason          TEXT,
    ip_address      VARCHAR(64),
    user_agent      TEXT,
    correlation_id  VARCHAR(128),
    created_at      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS module_access_denial_logs (
    id                  UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    tenant_id           UUID,
    user_id             UUID,
    module_code         VARCHAR(64) NOT NULL,
    feature_code        VARCHAR(128),
    endpoint            VARCHAR(512),
    denial_reason       VARCHAR(64) NOT NULL,
    subscription_status VARCHAR(32),
    entitlement_status  VARCHAR(32),
    created_at          TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now()
);

CREATE INDEX IF NOT EXISTS idx_tenant_feature_entitlements_tenant ON tenant_feature_entitlements(tenant_id, module_code);
CREATE INDEX IF NOT EXISTS idx_entitlement_audit_logs_tenant ON entitlement_audit_logs(tenant_id, module_code, created_at DESC);
CREATE INDEX IF NOT EXISTS idx_module_access_denial_logs_tenant ON module_access_denial_logs(tenant_id, created_at DESC);
CREATE INDEX IF NOT EXISTS idx_tenant_entitlement_overrides_tenant ON tenant_entitlement_overrides(tenant_id);
CREATE INDEX IF NOT EXISTS idx_tenant_plan_snapshots_tenant ON tenant_plan_snapshots(tenant_id, captured_at DESC);
