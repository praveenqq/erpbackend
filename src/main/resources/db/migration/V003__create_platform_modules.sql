-- Platform: ERP module registry and tenant entitlements

CREATE TABLE erp_modules (
    id              UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    code            VARCHAR(64) NOT NULL,
    name            VARCHAR(255) NOT NULL,
    description     TEXT,
    created_at      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now(),
    CONSTRAINT uq_erp_modules_code UNIQUE (code)
);

CREATE TABLE tenant_module_entitlements (
    id              UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    tenant_id       UUID NOT NULL REFERENCES tenants(id) ON DELETE CASCADE,
    module_code     VARCHAR(64) NOT NULL,
    status          VARCHAR(32) NOT NULL,
    created_at      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now(),
    updated_at      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now(),
    CONSTRAINT uq_tenant_module UNIQUE (tenant_id, module_code)
);

CREATE INDEX idx_tenant_module_entitlements_tenant_id ON tenant_module_entitlements(tenant_id);
CREATE INDEX idx_tenant_module_entitlements_status ON tenant_module_entitlements(status);
CREATE INDEX idx_tenant_module_entitlements_created_at ON tenant_module_entitlements(created_at);
