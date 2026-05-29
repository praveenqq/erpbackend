-- Subscription history, change requests, scheduled changes

CREATE TABLE subscription_events (
    id              UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    subscription_id UUID NOT NULL REFERENCES subscriptions(id) ON DELETE CASCADE,
    tenant_id       UUID NOT NULL REFERENCES tenants(id) ON DELETE CASCADE,
    event_type      VARCHAR(64) NOT NULL,
    actor_user_id   UUID,
    old_value       JSONB,
    new_value       JSONB,
    reason          TEXT,
    created_at      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now()
);

CREATE TABLE subscription_change_requests (
    id              UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    subscription_id UUID NOT NULL REFERENCES subscriptions(id) ON DELETE CASCADE,
    tenant_id       UUID NOT NULL REFERENCES tenants(id) ON DELETE CASCADE,
    change_type     VARCHAR(32) NOT NULL,
    old_plan_id     UUID REFERENCES plans(id),
    new_plan_id     UUID REFERENCES plans(id),
    effective_at    TIMESTAMP WITH TIME ZONE NOT NULL,
    requested_by    UUID,
    status          VARCHAR(32) NOT NULL DEFAULT 'PENDING',
    reason          TEXT,
    preview_amount  NUMERIC(19, 4),
    created_at      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now(),
    updated_at      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now()
);

CREATE TABLE scheduled_subscription_changes (
    id              UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    change_request_id UUID NOT NULL REFERENCES subscription_change_requests(id) ON DELETE CASCADE,
    subscription_id UUID NOT NULL REFERENCES subscriptions(id) ON DELETE CASCADE,
    scheduled_for   TIMESTAMP WITH TIME ZONE NOT NULL,
    status          VARCHAR(32) NOT NULL DEFAULT 'SCHEDULED',
    processed_at    TIMESTAMP WITH TIME ZONE,
    created_at      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now()
);

CREATE INDEX idx_subscription_events_tenant_subscription ON subscription_events(tenant_id, subscription_id);
CREATE INDEX idx_subscription_events_created_at ON subscription_events(created_at);
CREATE INDEX idx_subscription_change_requests_subscription ON subscription_change_requests(subscription_id);
CREATE INDEX idx_scheduled_subscription_changes_scheduled_for ON scheduled_subscription_changes(scheduled_for);
