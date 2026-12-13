--liquibase formatted sql

--changeset ekipa01:1
CREATE TABLE plant_species (
    id UUID PRIMARY KEY,
    common_name VARCHAR(255),
    scientific_name VARCHAR(255) NOT NULL,
    dryness INTEGER NOT NULL,
    indoor	BOOLEAN NOT NULL
);