CREATE TABLE users (
                       id            BIGSERIAL PRIMARY KEY,
                       email         VARCHAR(150) NOT NULL UNIQUE,
                       password_hash VARCHAR(100) NOT NULL,
                       created_at    TIMESTAMPTZ  NOT NULL DEFAULT now()
);

ALTER TABLE projects ADD COLUMN owner_id BIGINT REFERENCES users(id);