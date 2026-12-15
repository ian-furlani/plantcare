--liquibase formatted sql

--changeset ekipa01:2
CREATE TABLE users (
    id UUID PRIMARY KEY,
    username VARCHAR(255) UNIQUE
);

--changeset ekipa01:3
CREATE TABLE plant_ownership (
    id UUID PRIMARY KEY,
    plant_species_id UUID REFERENCES plant_species(id) ON DELETE CASCADE NOT NULL,
    owner_id UUID REFERENCES users(id) ON DELETE CASCADE NOT NULL,
    dryness_counter INTEGER NOT NULL DEFAULT 0
);
