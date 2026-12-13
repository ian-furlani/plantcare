--liquibase formatted sql

--changeset ekipa01:2
CREATE TABLE users (
    id UUID PRIMARY KEY,
    username VARCHAR(255)
);

--changeset ekipa01:3
CREATE TABLE plant_ownership (
    id UUID PRIMARY KEY,
    plant_id UUID REFERENCES plants(id) ON DELETE CASCADE,
    owner_id UUID REFERENCES users(id) ON DELETE CASCADE
);
