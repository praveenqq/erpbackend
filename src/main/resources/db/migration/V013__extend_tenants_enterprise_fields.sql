-- Extend tenants with enterprise fields, lifecycle timestamps, soft delete, optimistic locking

ALTER TABLE tenants RENAME COLUMN name TO display_name;

ALTER TABLE tenants ADD COLUMN legal_name VARCHAR(255);
UPDATE tenants SET legal_name = display_name WHERE legal_name IS NULL;
ALTER TABLE tenants ALTER COLUMN legal_name SET NOT NULL;

ALTER TABLE tenants ADD COLUMN primary_region VARCHAR(64);
ALTER TABLE tenants ADD COLUMN country_code VARCHAR(8);
ALTER TABLE tenants ADD COLUMN default_currency VARCHAR(8) NOT NULL DEFAULT 'USD';
ALTER TABLE tenants ADD COLUMN default_timezone VARCHAR(64) NOT NULL DEFAULT 'UTC';
ALTER TABLE tenants ADD COLUMN default_locale VARCHAR(16) NOT NULL DEFAULT 'en-US';
ALTER TABLE tenants ADD COLUMN industry VARCHAR(128);
ALTER TABLE tenants ADD COLUMN company_size VARCHAR(32);
ALTER TABLE tenants ADD COLUMN owner_user_id UUID;
ALTER TABLE tenants ADD COLUMN billing_customer_id VARCHAR(128);
ALTER TABLE tenants ADD COLUMN primary_contact_name VARCHAR(255);
ALTER TABLE tenants ADD COLUMN primary_contact_email VARCHAR(255);
ALTER TABLE tenants ADD COLUMN primary_contact_phone VARCHAR(64);
ALTER TABLE tenants ADD COLUMN technical_contact_name VARCHAR(255);
ALTER TABLE tenants ADD COLUMN technical_contact_email VARCHAR(255);
ALTER TABLE tenants ADD COLUMN technical_contact_phone VARCHAR(64);
ALTER TABLE tenants ADD COLUMN support_tier VARCHAR(32) NOT NULL DEFAULT 'STANDARD';
ALTER TABLE tenants ADD COLUMN status_reason TEXT;
ALTER TABLE tenants ADD COLUMN setup_status VARCHAR(32) NOT NULL DEFAULT 'NOT_STARTED';
ALTER TABLE tenants ADD COLUMN trial_starts_at TIMESTAMP WITH TIME ZONE;
ALTER TABLE tenants ADD COLUMN trial_ends_at TIMESTAMP WITH TIME ZONE;
ALTER TABLE tenants ADD COLUMN activated_at TIMESTAMP WITH TIME ZONE;
ALTER TABLE tenants ADD COLUMN suspended_at TIMESTAMP WITH TIME ZONE;
ALTER TABLE tenants ADD COLUMN cancelled_at TIMESTAMP WITH TIME ZONE;
ALTER TABLE tenants ADD COLUMN archived_at TIMESTAMP WITH TIME ZONE;
ALTER TABLE tenants ADD COLUMN metadata JSONB NOT NULL DEFAULT '{}'::jsonb;
ALTER TABLE tenants ADD COLUMN version INTEGER NOT NULL DEFAULT 0;
ALTER TABLE tenants ADD COLUMN deleted_at TIMESTAMP WITH TIME ZONE;
ALTER TABLE tenants ADD COLUMN created_by UUID;
ALTER TABLE tenants ADD COLUMN updated_by UUID;

CREATE INDEX idx_tenants_slug ON tenants(slug);
CREATE INDEX idx_tenants_code ON tenants(code);
CREATE INDEX idx_tenants_type ON tenants(type);
CREATE INDEX idx_tenants_country ON tenants(country_code);
CREATE INDEX idx_tenants_billing_customer_id ON tenants(billing_customer_id);
CREATE INDEX idx_tenants_deleted_at ON tenants(deleted_at) WHERE deleted_at IS NULL;
