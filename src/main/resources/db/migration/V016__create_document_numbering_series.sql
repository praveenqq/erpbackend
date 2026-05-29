-- Per-tenant document numbering sequences

CREATE TABLE document_numbering_series (
    id              UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    tenant_id       UUID NOT NULL REFERENCES tenants(id) ON DELETE CASCADE,
    document_type   VARCHAR(64) NOT NULL,
    prefix          VARCHAR(32) NOT NULL DEFAULT '',
    next_number     BIGINT NOT NULL DEFAULT 1,
    padding         INTEGER NOT NULL DEFAULT 5,
    created_at      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now(),
    updated_at      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now(),
    CONSTRAINT uq_document_numbering_series UNIQUE (tenant_id, document_type)
);

CREATE INDEX idx_document_numbering_series_tenant_id ON document_numbering_series(tenant_id);
