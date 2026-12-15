--liquibase formatted sql

--changeset ekipa01:1
CREATE TABLE plant_species (
    id UUID PRIMARY KEY,
    perenual_species_id INTEGER NOT NULL,
    common_name VARCHAR(255),
    scientific_name VARCHAR(255) NOT NULL,
    watering_interval INTEGER NOT NULL,
    watering_interval_unit VARCHAR(255) NOT NULL,
    indoor	BOOLEAN NOT NULL
);