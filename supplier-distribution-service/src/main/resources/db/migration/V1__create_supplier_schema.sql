CREATE TABLE suppliers (
    id             UUID PRIMARY KEY,
    name           VARCHAR(150) NOT NULL,
    contact        VARCHAR(150),
    phone          VARCHAR(30),
    registered     BOOLEAN      NOT NULL,
    owner_store_id UUID,
    created_at     TIMESTAMPTZ  NOT NULL,
    updated_at     TIMESTAMPTZ  NOT NULL,
    -- A supplier outside the platform always belongs to the store that registered it.
    CONSTRAINT ck_suppliers_owner CHECK (registered OR owner_store_id IS NOT NULL)
);

CREATE INDEX idx_suppliers_registered ON suppliers (name) WHERE registered;

CREATE TABLE supplier_stores (
    supplier_id   UUID        NOT NULL REFERENCES suppliers (id),
    store_id      UUID        NOT NULL,
    authorized    BOOLEAN     NOT NULL,
    authorized_at TIMESTAMPTZ,
    created_at    TIMESTAMPTZ NOT NULL,
    updated_at    TIMESTAMPTZ NOT NULL,
    PRIMARY KEY (supplier_id, store_id)
);

CREATE INDEX idx_supplier_stores_store ON supplier_stores (store_id);

CREATE TABLE store_directory (
    store_id   UUID PRIMARY KEY,
    name       VARCHAR(120) NOT NULL,
    zone       VARCHAR(100) NOT NULL,
    updated_at TIMESTAMPTZ  NOT NULL
);

CREATE TABLE purchase_requests (
    order_id    UUID PRIMARY KEY,
    supplier_id UUID           NOT NULL REFERENCES suppliers (id),
    store_id    UUID           NOT NULL,
    status      VARCHAR(30)    NOT NULL CHECK (status IN ('PENDING', 'ACCEPTED', 'CANCELLED')),
    issued_at   TIMESTAMPTZ    NOT NULL,
    accepted_at TIMESTAMPTZ,
    total       NUMERIC(12, 2) NOT NULL CHECK (total >= 0),
    payload     JSONB          NOT NULL,
    created_at  TIMESTAMPTZ    NOT NULL,
    updated_at  TIMESTAMPTZ    NOT NULL
);

CREATE INDEX idx_purchase_requests_supplier ON purchase_requests (supplier_id, status, issued_at DESC);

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

CREATE TABLE processed_events (
    event_id     UUID PRIMARY KEY,
    event_type   VARCHAR(100) NOT NULL,
    processed_at TIMESTAMPTZ  NOT NULL
);
