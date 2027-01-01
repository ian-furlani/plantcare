--liquibase formatted sql

--changeset ekipa01:6
-- users now live in Keycloak; owner_id holds the token's subject
ALTER TABLE plant_ownership DROP CONSTRAINT plant_ownership_owner_id_fkey;
ALTER TABLE plant_ownership ADD owner_email TEXT;
DROP TABLE users;
