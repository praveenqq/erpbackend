-- Entitlement change history for subscription support and mismatch repair

CREATE TABLE subscription_entitlement_history (
    id              UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    subscription_id UUID NOT NULL REFERENCES subscriptions(id) ON DELETE CASCADE,
    tenant_id       UUID NOT NULL REFERENCES tenants(id) ON DELETE CASCADE,
    module_code     VARCHAR(64) NOT NULL,
    old_status      VARCHAR(32),
    new_status      VARCHAR(32) NOT NULL,
    reason          TEXT,
    created_at      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now()
);

CREATE INDEX idx_subscription_entitlement_history_subscription
    ON subscription_entitlement_history(subscription_id, created_at DESC);
CREATE INDEX idx_subscription_entitlement_history_tenant
    ON subscription_entitlement_history(tenant_id, created_at DESC);
