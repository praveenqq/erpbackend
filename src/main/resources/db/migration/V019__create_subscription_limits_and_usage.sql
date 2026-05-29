-- Subscription limits and tenant usage tracking

CREATE TABLE subscription_limits (
    id              UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    subscription_id UUID NOT NULL REFERENCES subscriptions(id) ON DELETE CASCADE,
    limit_code      VARCHAR(64) NOT NULL,
    limit_value     BIGINT NOT NULL,
    created_at      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now(),
    CONSTRAINT uq_subscription_limits UNIQUE (subscription_id, limit_code)
);

CREATE TABLE tenant_usage_counters (
    id              UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    tenant_id       UUID NOT NULL REFERENCES tenants(id) ON DELETE CASCADE,
    counter_code    VARCHAR(64) NOT NULL,
    period_key      VARCHAR(16) NOT NULL,
    current_value   BIGINT NOT NULL DEFAULT 0,
    limit_value     BIGINT,
    updated_at      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now(),
    CONSTRAINT uq_tenant_usage_counters UNIQUE (tenant_id, counter_code, period_key)
);

CREATE TABLE tenant_usage_events (
    id              UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    tenant_id       UUID NOT NULL REFERENCES tenants(id) ON DELETE CASCADE,
    event_type      VARCHAR(64) NOT NULL,
    delta           BIGINT NOT NULL DEFAULT 1,
    metadata        JSONB NOT NULL DEFAULT '{}'::jsonb,
    created_at      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now()
);

CREATE INDEX idx_subscription_limits_subscription_id ON subscription_limits(subscription_id);
CREATE INDEX idx_tenant_usage_counters_tenant_period ON tenant_usage_counters(tenant_id, period_key);
CREATE INDEX idx_tenant_usage_events_tenant_id ON tenant_usage_events(tenant_id);
CREATE INDEX idx_tenant_usage_events_created_at ON tenant_usage_events(created_at);
