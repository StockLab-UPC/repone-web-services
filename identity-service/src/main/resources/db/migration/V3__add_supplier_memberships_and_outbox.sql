-- Distributor executives (US17, US18). supplier_id is a logical reference to Supplier & Distribution.
CREATE TABLE supplier_memberships (
    user_id       UUID         NOT NULL REFERENCES users (id),
    supplier_id   UUID         NOT NULL,
    supplier_name VARCHAR(150) NOT NULL,
    role          VARCHAR(30)  NOT NULL CHECK (role IN ('EXECUTIVE')),
    active        BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at    TIMESTAMPTZ  NOT NULL DEFAULT now(),
    PRIMARY KEY (user_id, supplier_id)
);

CREATE INDEX idx_supplier_memberships_supplier ON supplier_memberships (supplier_id);

CREATE TABLE outbox (
    id           UUID PRIMARY KEY,
    aggregate_id UUID         NOT NULL,
    event_type   VARCHAR(100) NOT NULL,
    payload      JSONB        NOT NULL,
    occurred_at  TIMESTAMPTZ  NOT NULL,
    published_at TIMESTAMPTZ,
    attempts     INTEGER      NOT NULL DEFAULT 0
);

CREATE INDEX idx_outbox_pending ON outbox (occurred_at) WHERE published_at IS NULL;
