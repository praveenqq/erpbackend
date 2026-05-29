ALTER TABLE subscriptions
    ALTER COLUMN version TYPE BIGINT USING version::bigint;
