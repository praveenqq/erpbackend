-- Extend subscriptions with full SaaS billing lifecycle fields

ALTER TABLE subscriptions ADD COLUMN billing_cycle VARCHAR(32) NOT NULL DEFAULT 'MONTHLY';
ALTER TABLE subscriptions ADD COLUMN current_period_start TIMESTAMP WITH TIME ZONE;
ALTER TABLE subscriptions ADD COLUMN current_period_end TIMESTAMP WITH TIME ZONE;
ALTER TABLE subscriptions ADD COLUMN trial_start TIMESTAMP WITH TIME ZONE;
ALTER TABLE subscriptions ADD COLUMN trial_end TIMESTAMP WITH TIME ZONE;
ALTER TABLE subscriptions ADD COLUMN cancel_at_period_end BOOLEAN NOT NULL DEFAULT FALSE;
ALTER TABLE subscriptions ADD COLUMN cancelled_at TIMESTAMP WITH TIME ZONE;
ALTER TABLE subscriptions ADD COLUMN suspension_reason TEXT;
ALTER TABLE subscriptions ADD COLUMN grace_period_end TIMESTAMP WITH TIME ZONE;
ALTER TABLE subscriptions ADD COLUMN renewal_at TIMESTAMP WITH TIME ZONE;
ALTER TABLE subscriptions ADD COLUMN plan_version INTEGER NOT NULL DEFAULT 1;
ALTER TABLE subscriptions ADD COLUMN currency VARCHAR(8) NOT NULL DEFAULT 'USD';
ALTER TABLE subscriptions ADD COLUMN billing_country VARCHAR(8);
ALTER TABLE subscriptions ADD COLUMN billing_email VARCHAR(255);
ALTER TABLE subscriptions ADD COLUMN payment_provider VARCHAR(32) NOT NULL DEFAULT 'MANUAL';
ALTER TABLE subscriptions ADD COLUMN provider_customer_id VARCHAR(128);
ALTER TABLE subscriptions ADD COLUMN provider_subscription_id VARCHAR(128);
ALTER TABLE subscriptions ADD COLUMN plan_code VARCHAR(64);
ALTER TABLE subscriptions ADD COLUMN plan_name VARCHAR(255);
ALTER TABLE subscriptions ADD COLUMN price_amount NUMERIC(19, 4);
ALTER TABLE subscriptions ADD COLUMN included_modules_snapshot JSONB NOT NULL DEFAULT '[]'::jsonb;
ALTER TABLE subscriptions ADD COLUMN limits_snapshot JSONB NOT NULL DEFAULT '{}'::jsonb;
ALTER TABLE subscriptions ADD COLUMN metadata JSONB NOT NULL DEFAULT '{}'::jsonb;
ALTER TABLE subscriptions ADD COLUMN is_current BOOLEAN NOT NULL DEFAULT TRUE;
ALTER TABLE subscriptions ADD COLUMN contract_number VARCHAR(64);
ALTER TABLE subscriptions ADD COLUMN contract_start TIMESTAMP WITH TIME ZONE;
ALTER TABLE subscriptions ADD COLUMN contract_end TIMESTAMP WITH TIME ZONE;
ALTER TABLE subscriptions ADD COLUMN auto_renewal_enabled BOOLEAN NOT NULL DEFAULT TRUE;
ALTER TABLE subscriptions ADD COLUMN created_by UUID;
ALTER TABLE subscriptions ADD COLUMN updated_by UUID;
ALTER TABLE subscriptions ADD COLUMN version INTEGER NOT NULL DEFAULT 0;

UPDATE subscriptions SET current_period_start = starts_at WHERE current_period_start IS NULL;
UPDATE subscriptions SET current_period_end = ends_at WHERE current_period_end IS NULL AND ends_at IS NOT NULL;
UPDATE subscriptions SET trial_start = starts_at WHERE status = 'TRIAL' AND trial_start IS NULL;
UPDATE subscriptions SET trial_end = ends_at WHERE status = 'TRIAL' AND trial_end IS NULL AND ends_at IS NOT NULL;

UPDATE subscriptions SET status = 'TRIALING' WHERE status = 'TRIAL';

CREATE UNIQUE INDEX uq_subscriptions_current_per_tenant ON subscriptions(tenant_id) WHERE is_current = true;
CREATE UNIQUE INDEX uq_subscriptions_provider_subscription_id ON subscriptions(provider_subscription_id)
    WHERE provider_subscription_id IS NOT NULL;
CREATE INDEX idx_subscriptions_plan_id ON subscriptions(plan_id);
CREATE INDEX idx_subscriptions_period_end ON subscriptions(current_period_end);
CREATE INDEX idx_subscriptions_trial_end ON subscriptions(trial_end);
CREATE INDEX idx_subscriptions_provider_customer_id ON subscriptions(provider_customer_id);
