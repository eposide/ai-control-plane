-- V1__initial_schema.sql
-- Creates all tables for the Prompt Management Platform.

CREATE TABLE users (
    id            UUID         PRIMARY KEY,
    username      VARCHAR(100) NOT NULL UNIQUE,
    email         VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role          VARCHAR(50)  NOT NULL,
    created_at    TIMESTAMP    NOT NULL
);

CREATE TABLE prompts (
    id          UUID         PRIMARY KEY,
    key         VARCHAR(255) NOT NULL UNIQUE,
    name        VARCHAR(255) NOT NULL,
    description TEXT,
    category    VARCHAR(100),
    created_by  UUID         NOT NULL REFERENCES users(id),
    created_at  TIMESTAMP    NOT NULL,
    updated_at  TIMESTAMP    NOT NULL
);

CREATE INDEX idx_prompts_updated_at ON prompts (updated_at DESC);


CREATE TABLE prompt_versions (
    id                   UUID    PRIMARY KEY,
    prompt_id            UUID    NOT NULL REFERENCES prompts(id),
    version_number       INT     NOT NULL,
    content              TEXT    NOT NULL,
    variable_definitions TEXT,
    status               VARCHAR(50) NOT NULL,
    created_by           UUID    NOT NULL REFERENCES users(id),
    created_at           TIMESTAMP   NOT NULL,
    UNIQUE (prompt_id, version_number)
);

CREATE INDEX idx_prompt_versions_prompt_id ON prompt_versions (prompt_id);

CREATE TABLE environments (
    id   UUID        PRIMARY KEY,
    name VARCHAR(50) NOT NULL UNIQUE
);

CREATE TABLE publications (
    id             UUID      PRIMARY KEY,
    prompt_id      UUID      NOT NULL REFERENCES prompts(id),
    version_id     UUID      NOT NULL REFERENCES prompt_versions(id),
    environment_id UUID      NOT NULL REFERENCES environments(id),
    published_by   UUID      NOT NULL REFERENCES users(id),
    published_at   TIMESTAMP NOT NULL,
    UNIQUE (prompt_id, environment_id)
);

CREATE TABLE approval_requests (
    id           UUID        PRIMARY KEY,
    version_id   UUID        NOT NULL UNIQUE REFERENCES prompt_versions(id),
    requested_by UUID        NOT NULL REFERENCES users(id),
    reviewed_by  UUID        REFERENCES users(id),
    status       VARCHAR(50) NOT NULL,
    comments     TEXT,
    created_at   TIMESTAMP   NOT NULL,
    reviewed_at  TIMESTAMP
);

CREATE TABLE audit_events (
    id          UUID         PRIMARY KEY,
    entity_type VARCHAR(100) NOT NULL,
    entity_id   VARCHAR(255) NOT NULL,
    action      VARCHAR(100) NOT NULL,
    user_id     VARCHAR(255),
    old_value   TEXT,
    new_value   TEXT,
    timestamp   TIMESTAMP    NOT NULL
);

CREATE INDEX idx_audit_events_entity ON audit_events (entity_type, entity_id);
