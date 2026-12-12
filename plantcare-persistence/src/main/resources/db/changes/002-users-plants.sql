--liquibase formatted sql

--changeset ekipa01:1
CREATE TABLE users_plants (
    id UUID PRIMARY KEY,
    user_id UUID,
    plant_id UUID REFERENCES plants(id) ON DELETE CASCADE
);