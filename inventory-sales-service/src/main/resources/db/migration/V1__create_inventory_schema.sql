CREATE TABLE products (
    id         UUID PRIMARY KEY,
    store_id   UUID          NOT NULL,
    sku        VARCHAR(60)   NOT NULL,
    barcode    VARCHAR(80),
    name       VARCHAR(150)  NOT NULL,
    price      NUMERIC(12, 2) NOT NULL CHECK (price >= 0),
    created_at TIMESTAMPTZ   NOT NULL,
    updated_at TIMESTAMPTZ   NOT NULL,
    CONSTRAINT uq_products_store_sku UNIQUE (store_id, sku)
);

CREATE INDEX idx_products_store_name ON products (store_id, lower(name));
CREATE INDEX idx_products_store_barcode ON products (store_id, barcode);

CREATE TABLE stocks (
    product_id    UUID PRIMARY KEY REFERENCES products (id),
    quantity      INTEGER     NOT NULL CHECK (quantity >= 0),
    reorder_point INTEGER     NOT NULL CHECK (reorder_point >= 0),
    version       BIGINT      NOT NULL DEFAULT 0,
    updated_at    TIMESTAMPTZ NOT NULL
);

CREATE TABLE lots (
    id                 UUID PRIMARY KEY,
    product_id         UUID        NOT NULL REFERENCES products (id),
    expires_on         DATE        NOT NULL,
    remaining_quantity INTEGER     NOT NULL CHECK (remaining_quantity >= 0),
    created_at         TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX idx_lots_product_expiration ON lots (product_id, expires_on);

CREATE TABLE sales (
    id             UUID PRIMARY KEY,
    store_id       UUID        NOT NULL,
    client_sale_id UUID        NOT NULL,
    device_id      UUID,
    sold_at        TIMESTAMPTZ NOT NULL,
    synced_at      TIMESTAMPTZ,
    status         VARCHAR(30) NOT NULL,
    created_at     TIMESTAMPTZ NOT NULL,
    updated_at     TIMESTAMPTZ NOT NULL,
    CONSTRAINT uq_sales_store_client_sale UNIQUE (store_id, client_sale_id)
);

CREATE TABLE sale_lines (
    sale_id    UUID           NOT NULL REFERENCES sales (id),
    line_no    INTEGER        NOT NULL,
    product_id UUID           NOT NULL REFERENCES products (id),
    quantity   INTEGER        NOT NULL CHECK (quantity > 0),
    unit_price NUMERIC(12, 2) NOT NULL CHECK (unit_price >= 0),
    PRIMARY KEY (sale_id, line_no)
);

CREATE TABLE movements (
    id           UUID PRIMARY KEY,
    product_id   UUID        NOT NULL REFERENCES products (id),
    delta        INTEGER     NOT NULL,
    reason       VARCHAR(30) NOT NULL,
    reference_id UUID,
    created_at   TIMESTAMPTZ NOT NULL
);

CREATE INDEX idx_movements_product ON movements (product_id, created_at);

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
