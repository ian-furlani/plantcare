--liquibase formatted sql

--changeset ekipa01:5
ALTER TABLE users ADD email TEXT;
-- backfill existing rows with a placeholder before enforcing NOT NULL
UPDATE users SET email = COALESCE(username, id::text) || '@example.com';
ALTER TABLE users ALTER COLUMN email SET NOT NULL;
