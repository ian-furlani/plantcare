--liquibase formatted sql

--changeset ekipa01:7
-- emails are kept only in Keycloak
ALTER TABLE plant_ownership DROP COLUMN owner_email;
