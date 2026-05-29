ALTER TABLE tenants
    ALTER COLUMN version TYPE BIGINT USING version::bigint;
