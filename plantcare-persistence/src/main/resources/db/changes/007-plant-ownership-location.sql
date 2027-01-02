--liquibase formatted sql

--changeset ekipa01:8
ALTER TABLE plant_ownership ADD latitude NUMERIC(9, 6);
ALTER TABLE plant_ownership ADD longitude NUMERIC(9, 6);
