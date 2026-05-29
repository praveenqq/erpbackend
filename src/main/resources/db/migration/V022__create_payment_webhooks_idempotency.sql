-- Payment webhooks and API idempotency

CREATE TABLE payment_webhook_events (
    id              UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    provider        VARCHAR(32) NOT NULL,
    event_type      VARCHAR(128) NOT NULL,
    provider_event_id VARCHAR(128) NOT NULL,
    payload         JSONB NOT NULL,
    signature_valid BOOLEAN NOT NULL DEFAULT FALSE,
    status          VARCHAR(32) NOT NULL DEFAULT 'PENDING',
    processed_at    TIMESTAMP WITH TIME ZONE,
    error_message   TEXT,
    attempt_count   INTEGER NOT NULL DEFAULT 0,
    created_at      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now(),
    updated_at      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now(),
    CONSTRAINT uq_payment_webhook_provider_event UNIQUE (provider, provider_event_id)
);

CREATE TABLE idempotency_keys (
    id              UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    idempotency_key VARCHAR(128) NOT NULL,
    request_path    VARCHAR(255) NOT NULL,
    response_status INTEGER,
    response_body   JSONB,
    created_at      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now(),
    expires_at      TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT uq_idempotency_keys UNIQUE (idempotency_key, request_path)
);

CREATE INDEX idx_payment_webhook_events_status ON payment_webhook_events(status);
CREATE INDEX idx_payment_webhook_events_created_at ON payment_webhook_events(created_at);
CREATE INDEX idx_idempotency_keys_expires_at ON idempotency_keys(expires_at);
