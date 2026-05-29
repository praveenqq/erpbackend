-- Super admin actions, support sessions, tenant status history

CREATE TABLE super_admin_actions (
    id                  UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    actor_user_id       UUID NOT NULL,
    action_type         VARCHAR(64) NOT NULL,
    target_tenant_id    UUID REFERENCES tenants(id) ON DELETE SET NULL,
    target_entity_type  VARCHAR(64),
    target_entity_id    UUID,
    reason              TEXT,
    before_value        JSONB,
    after_value         JSONB,
    ip_address          VARCHAR(64),
    user_agent          TEXT,
    correlation_id      VARCHAR(64),
    created_at          TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now()
);

CREATE TABLE support_sessions (
    id                  UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    actor_user_id       UUID NOT NULL,
    target_tenant_id    UUID NOT NULL REFERENCES tenants(id) ON DELETE CASCADE,
    mode                VARCHAR(32) NOT NULL DEFAULT 'READ_ONLY',
    status              VARCHAR(32) NOT NULL DEFAULT 'ACTIVE',
    reason              TEXT NOT NULL,
    customer_consent    BOOLEAN NOT NULL DEFAULT FALSE,
    expires_at          TIMESTAMP WITH TIME ZONE NOT NULL,
    ended_at            TIMESTAMP WITH TIME ZONE,
    created_at          TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now(),
    updated_at          TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now()
);

CREATE TABLE tenant_status_history (
    id                  UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    tenant_id           UUID NOT NULL REFERENCES tenants(id) ON DELETE CASCADE,
    old_status          VARCHAR(50),
    new_status          VARCHAR(50) NOT NULL,
    actor_user_id       UUID,
    reason              TEXT,
    created_at          TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now()
);

CREATE INDEX idx_super_admin_actions_tenant ON super_admin_actions(target_tenant_id, created_at DESC);
CREATE INDEX idx_super_admin_actions_actor ON super_admin_actions(actor_user_id, created_at DESC);
CREATE INDEX idx_super_admin_actions_type ON super_admin_actions(action_type);
CREATE INDEX idx_support_sessions_tenant ON support_sessions(target_tenant_id, status);
CREATE INDEX idx_support_sessions_actor ON support_sessions(actor_user_id, status);
CREATE INDEX idx_tenant_status_history_tenant ON tenant_status_history(tenant_id, created_at DESC);
