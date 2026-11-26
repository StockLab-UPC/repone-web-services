-- Read model of the rotation panel (US17). Every table is a projection built from events.
CREATE TABLE stores (
    store_id   UUID PRIMARY KEY,
    name       VARCHAR(120) NOT NULL,
    zone       VARCHAR(100) NOT NULL,
    updated_at TIMESTAMPTZ  NOT NULL
);

-- sku, name and stock stay null while only some of the product events have arrived.
CREATE TABLE products (
    product_id    UUID PRIMARY KEY,
    store_id      UUID        NOT NULL,
    sku           VARCHAR(60),
    name          VARCHAR(150),
    supplier_id   UUID,
    stock         INTEGER CHECK (stock >= 0),
    reorder_point INTEGER CHECK (reorder_point >= 0),
    updated_at    TIMESTAMPTZ NOT NULL
);

CREATE INDEX idx_products_supplier ON products (supplier_id, store_id);

CREATE TABLE supplier_stores (
    supplier_id UUID        NOT NULL,
    store_id    UUID        NOT NULL,
    authorized  BOOLEAN     NOT NULL,
    updated_at  TIMESTAMPTZ NOT NULL,
    PRIMARY KEY (supplier_id, store_id)
);

CREATE TABLE rotation_daily (
    store_id      UUID           NOT NULL,
    product_id    UUID           NOT NULL,
    business_date DATE           NOT NULL,
    zone          VARCHAR(100),
    supplier_id   UUID,
    units_sold    INTEGER        NOT NULL CHECK (units_sold >= 0),
    revenue       NUMERIC(12, 2) NOT NULL CHECK (revenue >= 0),
    PRIMARY KEY (store_id, product_id, business_date)
);

CREATE INDEX idx_rotation_daily_product ON rotation_daily (product_id, business_date);
CREATE INDEX idx_rotation_daily_supplier ON rotation_daily (supplier_id, business_date);

CREATE TABLE processed_events (
    event_id     UUID PRIMARY KEY,
    event_type   VARCHAR(100) NOT NULL,
    processed_at TIMESTAMPTZ  NOT NULL
);
