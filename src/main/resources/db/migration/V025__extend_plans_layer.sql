-- Extend plans layer for full SaaS pricing/entitlement control

ALTER TABLE plans ADD COLUMN IF NOT EXISTS description TEXT;
ALTER TABLE plans ADD COLUMN IF NOT EXISTS visibility VARCHAR(32) NOT NULL DEFAULT 'PUBLIC';
ALTER TABLE plans ADD COLUMN IF NOT EXISTS status VARCHAR(32) NOT NULL DEFAULT 'DRAFT';
ALTER TABLE plans ADD COLUMN IF NOT EXISTS plan_type VARCHAR(32) NOT NULL DEFAULT 'STANDARD';
ALTER TABLE plans ADD COLUMN IF NOT EXISTS is_public BOOLEAN NOT NULL DEFAULT TRUE;
ALTER TABLE plans ADD COLUMN IF NOT EXISTS is_custom BOOLEAN NOT NULL DEFAULT FALSE;
ALTER TABLE plans ADD COLUMN IF NOT EXISTS trial_days INTEGER;
ALTER TABLE plans ADD COLUMN IF NOT EXISTS current_version INTEGER NOT NULL DEFAULT 1;

ALTER TABLE plan_versions ADD COLUMN IF NOT EXISTS effective_from TIMESTAMP WITH TIME ZONE;
ALTER TABLE plan_versions ADD COLUMN IF NOT EXISTS effective_until TIMESTAMP WITH TIME ZONE;
ALTER TABLE plan_versions ADD COLUMN IF NOT EXISTS status VARCHAR(32) NOT NULL DEFAULT 'DRAFT';
ALTER TABLE plan_versions ADD COLUMN IF NOT EXISTS updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now();

CREATE TABLE IF NOT EXISTS plan_prices (
    id                  UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    plan_version_id     UUID NOT NULL REFERENCES plan_versions(id) ON DELETE CASCADE,
    currency            VARCHAR(8) NOT NULL DEFAULT 'USD',
    billing_cycle       VARCHAR(32) NOT NULL,
    amount              NUMERIC(19, 4) NOT NULL,
    country_code        VARCHAR(8),
    tax_inclusive       BOOLEAN NOT NULL DEFAULT FALSE,
    created_at          TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now(),
    updated_at          TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now(),
    CONSTRAINT uq_plan_prices_version_cycle_currency_country
        UNIQUE (plan_version_id, billing_cycle, currency, country_code)
);

CREATE TABLE IF NOT EXISTS plan_module_entitlements (
    id                  UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    plan_version_id     UUID NOT NULL REFERENCES plan_versions(id) ON DELETE CASCADE,
    module_code         VARCHAR(64) NOT NULL,
    status              VARCHAR(32) NOT NULL DEFAULT 'INCLUDED',
    is_included         BOOLEAN NOT NULL DEFAULT TRUE,
    created_at          TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now(),
    updated_at          TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now(),
    CONSTRAINT uq_plan_module_entitlements UNIQUE (plan_version_id, module_code)
);

CREATE TABLE IF NOT EXISTS plan_feature_entitlements (
    id                  UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    plan_version_id     UUID NOT NULL REFERENCES plan_versions(id) ON DELETE CASCADE,
    feature_code        VARCHAR(128) NOT NULL,
    enabled             BOOLEAN NOT NULL DEFAULT TRUE,
    created_at          TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now(),
    updated_at          TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now(),
    CONSTRAINT uq_plan_feature_entitlements UNIQUE (plan_version_id, feature_code)
);

CREATE TABLE IF NOT EXISTS plan_limits (
    id                  UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    plan_version_id     UUID NOT NULL REFERENCES plan_versions(id) ON DELETE CASCADE,
    limit_code          VARCHAR(64) NOT NULL,
    limit_value         BIGINT NOT NULL,
    limit_type          VARCHAR(32) NOT NULL DEFAULT 'COUNT',
    enforcement_type    VARCHAR(32) NOT NULL DEFAULT 'HARD_LIMIT',
    created_at          TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now(),
    updated_at          TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now(),
    CONSTRAINT uq_plan_limits_version_code UNIQUE (plan_version_id, limit_code)
);

CREATE TABLE IF NOT EXISTS plan_addons (
    id                  UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    plan_version_id     UUID NOT NULL REFERENCES plan_versions(id) ON DELETE CASCADE,
    addon_code          VARCHAR(64) NOT NULL,
    name                VARCHAR(255) NOT NULL,
    module_code         VARCHAR(64),
    price_amount        NUMERIC(19, 4) NOT NULL DEFAULT 0,
    currency            VARCHAR(8) NOT NULL DEFAULT 'USD',
    billing_cycle       VARCHAR(32) NOT NULL DEFAULT 'MONTHLY',
    created_at          TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now(),
    updated_at          TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now(),
    CONSTRAINT uq_plan_addons UNIQUE (plan_version_id, addon_code)
);

CREATE TABLE IF NOT EXISTS plan_upgrade_rules (
    id                  UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    from_plan_id        UUID NOT NULL REFERENCES plans(id) ON DELETE CASCADE,
    to_plan_id          UUID NOT NULL REFERENCES plans(id) ON DELETE CASCADE,
    allowed             BOOLEAN NOT NULL DEFAULT TRUE,
    proration_enabled   BOOLEAN NOT NULL DEFAULT TRUE,
    effective_immediately BOOLEAN NOT NULL DEFAULT TRUE,
    created_at          TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now(),
    CONSTRAINT uq_plan_upgrade_rules UNIQUE (from_plan_id, to_plan_id)
);

CREATE TABLE IF NOT EXISTS plan_audit_logs (
    id                  UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    plan_id             UUID NOT NULL REFERENCES plans(id) ON DELETE CASCADE,
    plan_version_id     UUID REFERENCES plan_versions(id) ON DELETE SET NULL,
    actor_user_id       UUID,
    action              VARCHAR(64) NOT NULL,
    old_value           JSONB,
    new_value           JSONB,
    reason              TEXT,
    created_at          TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now()
);

ALTER TABLE subscriptions ADD COLUMN IF NOT EXISTS plan_version_id UUID REFERENCES plan_versions(id);

CREATE INDEX IF NOT EXISTS idx_plans_status ON plans(status);
CREATE INDEX IF NOT EXISTS idx_plans_visibility ON plans(visibility);
CREATE INDEX IF NOT EXISTS idx_plan_prices_version_id ON plan_prices(plan_version_id);
CREATE INDEX IF NOT EXISTS idx_plan_module_entitlements_version ON plan_module_entitlements(plan_version_id);
CREATE INDEX IF NOT EXISTS idx_plan_limits_version_id ON plan_limits(plan_version_id);
CREATE INDEX IF NOT EXISTS idx_plan_audit_logs_plan_id ON plan_audit_logs(plan_id, created_at DESC);
CREATE INDEX IF NOT EXISTS idx_subscriptions_plan_version_id ON subscriptions(plan_version_id);
