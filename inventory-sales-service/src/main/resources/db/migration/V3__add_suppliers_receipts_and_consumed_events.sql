-- US13: supplier that usually brings each product. supplier_id is a logical reference.
CREATE TABLE product_suppliers (
    product_id  UUID PRIMARY KEY REFERENCES products (id),
    supplier_id UUID        NOT NULL,
    assigned_at TIMESTAMPTZ NOT NULL
);

CREATE INDEX idx_product_suppliers_supplier ON product_suppliers (supplier_id);

-- Local copy of the suppliers linked to each store (SupplierLinked events).
CREATE TABLE store_suppliers (
    store_id    UUID         NOT NULL,
    supplier_id UUID         NOT NULL,
    name        VARCHAR(150) NOT NULL,
    registered  BOOLEAN      NOT NULL,
    PRIMARY KEY (store_id, supplier_id)
);

-- US16 and QA06: a receipt raises the stock exactly once.
CREATE TABLE receipt_applications (
    receipt_id UUID PRIMARY KEY,
    order_id   UUID        NOT NULL,
    applied_at TIMESTAMPTZ NOT NULL
);

-- Idempotent Consumer: events of other contexts already applied.
CREATE TABLE processed_events (
    event_id     UUID PRIMARY KEY,
    event_type   VARCHAR(100) NOT NULL,
    processed_at TIMESTAMPTZ  NOT NULL
);

CREATE INDEX idx_lots_expiration ON lots (expires_on) WHERE remaining_quantity > 0;
CREATE INDEX idx_sales_store_sold_at ON sales (store_id, sold_at);
