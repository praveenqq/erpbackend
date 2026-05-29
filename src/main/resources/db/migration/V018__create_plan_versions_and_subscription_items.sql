-- Plan versioning and subscription line items / add-ons

CREATE TABLE plan_versions (
    id              UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    plan_id         UUID NOT NULL REFERENCES plans(id) ON DELETE CASCADE,
    version         INTEGER NOT NULL,
    code            VARCHAR(64) NOT NULL,
    name            VARCHAR(255) NOT NULL,
    billing_cycle   VARCHAR(32) NOT NULL,
    price_amount    NUMERIC(19, 4) NOT NULL DEFAULT 0,
    currency        VARCHAR(8) NOT NULL DEFAULT 'USD',
    included_modules JSONB NOT NULL DEFAULT '[]'::jsonb,
    limits_json     JSONB NOT NULL DEFAULT '{}'::jsonb,
    active          BOOLEAN NOT NULL DEFAULT TRUE,
    created_at      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now(),
    CONSTRAINT uq_plan_versions_plan_version UNIQUE (plan_id, version)
);

CREATE TABLE subscription_items (
    id              UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    subscription_id UUID NOT NULL REFERENCES subscriptions(id) ON DELETE CASCADE,
    tenant_id       UUID NOT NULL REFERENCES tenants(id) ON DELETE CASCADE,
    item_type       VARCHAR(32) NOT NULL,
    item_code       VARCHAR(64) NOT NULL,
    name            VARCHAR(255) NOT NULL,
    quantity        INTEGER NOT NULL DEFAULT 1,
    unit_price      NUMERIC(19, 4) NOT NULL DEFAULT 0,
    currency        VARCHAR(8) NOT NULL DEFAULT 'USD',
    status          VARCHAR(32) NOT NULL DEFAULT 'ACTIVE',
    metadata        JSONB NOT NULL DEFAULT '{}'::jsonb,
    created_at      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now(),
    updated_at      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now(),
    CONSTRAINT uq_subscription_items_code UNIQUE (subscription_id, item_code)
);

CREATE TABLE subscription_item_prices (
    id                  UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    subscription_item_id UUID NOT NULL REFERENCES subscription_items(id) ON DELETE CASCADE,
    billing_cycle       VARCHAR(32) NOT NULL,
    amount              NUMERIC(19, 4) NOT NULL,
    currency            VARCHAR(8) NOT NULL DEFAULT 'USD',
    effective_from      TIMESTAMP WITH TIME ZONE NOT NULL,
    effective_to        TIMESTAMP WITH TIME ZONE,
    created_at          TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now()
);

CREATE TABLE subscription_addons (
    id              UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    subscription_id UUID NOT NULL REFERENCES subscriptions(id) ON DELETE CASCADE,
    addon_code      VARCHAR(64) NOT NULL,
    name            VARCHAR(255) NOT NULL,
    module_code     VARCHAR(64),
    quantity        INTEGER NOT NULL DEFAULT 1,
    status          VARCHAR(32) NOT NULL DEFAULT 'ACTIVE',
    created_at      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now(),
    updated_at      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now(),
    CONSTRAINT uq_subscription_addons UNIQUE (subscription_id, addon_code)
);

CREATE INDEX idx_plan_versions_plan_id ON plan_versions(plan_id);
CREATE INDEX idx_subscription_items_subscription_id ON subscription_items(subscription_id);
CREATE INDEX idx_subscription_items_tenant_id ON subscription_items(tenant_id);
CREATE INDEX idx_subscription_addons_subscription_id ON subscription_addons(subscription_id);
