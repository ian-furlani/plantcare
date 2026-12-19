--liquibase formatted sql

--changeset ekipa01:4
INSERT INTO users (id, username)
VALUES ('00000000-0000-0000-0000-000000000001', 'dev')
ON CONFLICT DO NOTHING;
