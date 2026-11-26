CREATE TABLE users (
    id            UUID PRIMARY KEY,
    email         VARCHAR(254) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    full_name     VARCHAR(120) NOT NULL,
    active        BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at    TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at    TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE TABLE stores (
    id            UUID PRIMARY KEY,
    name          VARCHAR(120) NOT NULL,
    zone          VARCHAR(100) NOT NULL,
    owner_user_id UUID         NOT NULL REFERENCES users (id),
    created_at    TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at    TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE TABLE memberships (
    user_id    UUID        NOT NULL REFERENCES users (id),
    store_id   UUID        NOT NULL REFERENCES stores (id),
    role       VARCHAR(30) NOT NULL CHECK (role IN ('OWNER', 'CLERK')),
    active     BOOLEAN     NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    PRIMARY KEY (user_id, store_id)
);

CREATE INDEX idx_memberships_store ON memberships (store_id);
