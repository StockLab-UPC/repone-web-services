-- Demo data for local environments: catalog of "Minimarket Don Jorge", usual supplier of each
-- product, lots about to expire and six weeks of sales, so Replenishment and Analytics have a
-- history to work with. Every row also gets its integration event in the outbox, so the other
-- services build their projections through the normal pipeline.

INSERT INTO products (id, store_id, sku, barcode, name, price, created_at, updated_at) VALUES
    ('10000000-0000-4000-8000-000000000011', '00000000-0000-4000-8000-000000000102', 'AR-COS-1K', '7750243000011', 'Arroz Costeño 1kg', 5.30, now(), now()),
    ('10000000-0000-4000-8000-000000000012', '00000000-0000-4000-8000-000000000102', 'AC-PRI-1L', '7750243000028', 'Aceite Primor 1L', 12.10, now(), now()),
    ('10000000-0000-4000-8000-000000000013', '00000000-0000-4000-8000-000000000102', 'IK-500', '7750243000035', 'Inca Kola 500ml', 2.60, now(), now()),
    ('10000000-0000-4000-8000-000000000014', '00000000-0000-4000-8000-000000000102', 'LE-GLO-400', '7751271001234', 'Leche Gloria 400g', 4.30, now(), now()),
    ('10000000-0000-4000-8000-000000000015', '00000000-0000-4000-8000-000000000102', 'GA-SOD-6', '7750243000042', 'Galletas Soda 6 unid.', 1.30, now(), now());

INSERT INTO stocks (product_id, quantity, reorder_point, version, updated_at) VALUES
    ('10000000-0000-4000-8000-000000000011', 22, 10, 0, now()),
    ('10000000-0000-4000-8000-000000000012', 5, 6, 0, now()),
    ('10000000-0000-4000-8000-000000000013', 60, 15, 0, now()),
    ('10000000-0000-4000-8000-000000000014', 18, 12, 0, now()),
    ('10000000-0000-4000-8000-000000000015', 9, 8, 0, now());

INSERT INTO movements (id, product_id, delta, reason, reference_id, created_at)
SELECT gen_random_uuid(), s.product_id, s.quantity, 'INITIAL_STOCK', s.product_id, now()
FROM stocks s
WHERE s.product_id IN ('10000000-0000-4000-8000-000000000011', '10000000-0000-4000-8000-000000000012',
                       '10000000-0000-4000-8000-000000000013', '10000000-0000-4000-8000-000000000014',
                       '10000000-0000-4000-8000-000000000015');

-- Usual suppliers: Distribuidora Lima Norte (registered on Repone) and Mayorista Don Pepe
-- (orders go by WhatsApp). "Azúcar rubia 1kg" has none, to show US13 asking for one.
INSERT INTO product_suppliers (product_id, supplier_id, assigned_at) VALUES
    ('10000000-0000-4000-8000-000000000001', '20000000-0000-4000-8000-000000000201', now()),
    ('10000000-0000-4000-8000-000000000002', '20000000-0000-4000-8000-000000000201', now()),
    ('10000000-0000-4000-8000-000000000003', '20000000-0000-4000-8000-000000000202', now()),
    ('10000000-0000-4000-8000-000000000004', '20000000-0000-4000-8000-000000000202', now()),
    ('10000000-0000-4000-8000-000000000011', '20000000-0000-4000-8000-000000000201', now()),
    ('10000000-0000-4000-8000-000000000012', '20000000-0000-4000-8000-000000000201', now()),
    ('10000000-0000-4000-8000-000000000013', '20000000-0000-4000-8000-000000000201', now()),
    ('10000000-0000-4000-8000-000000000014', '20000000-0000-4000-8000-000000000201', now()),
    ('10000000-0000-4000-8000-000000000015', '20000000-0000-4000-8000-000000000201', now());

INSERT INTO lots (id, product_id, expires_on, remaining_quantity, created_at) VALUES
    ('40000000-0000-4000-8000-000000000001', '10000000-0000-4000-8000-000000000004', current_date + 6, 6, now()),
    ('40000000-0000-4000-8000-000000000002', '10000000-0000-4000-8000-000000000002', current_date + 20, 4, now()),
    ('40000000-0000-4000-8000-000000000003', '10000000-0000-4000-8000-000000000014', current_date + 9, 10, now());

-- Six weeks of sales: units per day around a base rate, one more on Saturdays. "Azúcar rubia 1kg"
-- only sells since 13 days ago, so Replenishment shows it as still learning (US07).
CREATE TEMP TABLE seed_sale_lines ON COMMIT DROP AS
WITH rates (product_id, base, days_of_history) AS (
    VALUES ('10000000-0000-4000-8000-000000000001'::uuid, 4, 42),
           ('10000000-0000-4000-8000-000000000002'::uuid, 2, 42),
           ('10000000-0000-4000-8000-000000000003'::uuid, 6, 42),
           ('10000000-0000-4000-8000-000000000004'::uuid, 3, 42),
           ('10000000-0000-4000-8000-000000000005'::uuid, 1, 13),
           ('10000000-0000-4000-8000-000000000011'::uuid, 5, 42),
           ('10000000-0000-4000-8000-000000000012'::uuid, 2, 42),
           ('10000000-0000-4000-8000-000000000013'::uuid, 8, 42),
           ('10000000-0000-4000-8000-000000000014'::uuid, 3, 42),
           ('10000000-0000-4000-8000-000000000015'::uuid, 2, 42)
), planned AS (
    SELECT p.store_id,
           p.id AS product_id,
           p.price,
           d.days_ago,
           r.base + ((d.days_ago * 7 + right(p.id::text, 2)::int) % 3) - 1
               + CASE WHEN extract(isodow FROM current_date - d.days_ago) = 6 THEN 1 ELSE 0 END AS units
    FROM rates r
    JOIN products p ON p.id = r.product_id
    CROSS JOIN generate_series(1, 42) AS d(days_ago)
    WHERE d.days_ago <= r.days_of_history
)
SELECT md5('demo-sale-' || store_id || '-' || days_ago)::uuid AS sale_id,
       store_id,
       product_id,
       price,
       units,
       ((current_date - days_ago) + time '18:30') AT TIME ZONE 'America/Lima' AS sold_at,
       row_number() OVER (PARTITION BY store_id, days_ago ORDER BY product_id) AS line_no
FROM planned
WHERE units > 0;

INSERT INTO sales (id, store_id, client_sale_id, device_id, sold_at, synced_at, status, created_at, updated_at)
SELECT DISTINCT sale_id, store_id, md5('demo-client-' || sale_id)::uuid, NULL::uuid, sold_at, NULL::timestamptz,
       'CONFIRMED', sold_at, sold_at
FROM seed_sale_lines;

INSERT INTO sale_lines (sale_id, line_no, product_id, quantity, unit_price)
SELECT sale_id, line_no, product_id, units, price FROM seed_sale_lines;

-- Integration events. eventId is the outbox id; instants are ISO-8601 in UTC.
INSERT INTO outbox (id, aggregate_id, event_type, payload, occurred_at)
SELECT e.event_id, e.product_id, 'ProductRegistered',
       jsonb_build_object(
           'eventId', e.event_id, 'schemaVersion', 1, 'eventType', 'ProductRegistered',
           'storeId', e.store_id,
           'occurredAt', to_char(e.occurred_at AT TIME ZONE 'UTC', 'YYYY-MM-DD"T"HH24:MI:SS.US"Z"'),
           'payload', jsonb_build_object(
               'storeId', e.store_id, 'productId', e.product_id, 'sku', e.sku, 'barcode', e.barcode,
               'name', e.name, 'price', e.price, 'quantity', e.quantity,
               'reorderPoint', e.reorder_point, 'supplierId', e.supplier_id)),
       e.occurred_at
FROM (SELECT gen_random_uuid() AS event_id, p.store_id, p.id AS product_id, p.sku, p.barcode, p.name,
             p.price, s.quantity, s.reorder_point, ps.supplier_id,
             now() - interval '60 days' AS occurred_at
      FROM products p
      JOIN stocks s ON s.product_id = p.id
      LEFT JOIN product_suppliers ps ON ps.product_id = p.id) e;

INSERT INTO outbox (id, aggregate_id, event_type, payload, occurred_at)
SELECT e.event_id, e.product_id, 'ProductSupplierAssigned',
       jsonb_build_object(
           'eventId', e.event_id, 'schemaVersion', 1, 'eventType', 'ProductSupplierAssigned',
           'storeId', e.store_id,
           'occurredAt', to_char(e.occurred_at AT TIME ZONE 'UTC', 'YYYY-MM-DD"T"HH24:MI:SS.US"Z"'),
           'payload', jsonb_build_object(
               'storeId', e.store_id, 'productId', e.product_id, 'supplierId', e.supplier_id)),
       e.occurred_at
FROM (SELECT gen_random_uuid() AS event_id, p.store_id, p.id AS product_id, ps.supplier_id,
             now() - interval '59 days' AS occurred_at
      FROM product_suppliers ps
      JOIN products p ON p.id = ps.product_id) e;

INSERT INTO outbox (id, aggregate_id, event_type, payload, occurred_at)
SELECT e.event_id, e.sale_id, 'SaleRegistered',
       jsonb_build_object(
           'eventId', e.event_id, 'schemaVersion', 1, 'eventType', 'SaleRegistered',
           'storeId', e.store_id,
           'occurredAt', to_char(e.sold_at AT TIME ZONE 'UTC', 'YYYY-MM-DD"T"HH24:MI:SS.US"Z"'),
           'payload', jsonb_build_object(
               'saleId', e.sale_id, 'storeId', e.store_id, 'clientSaleId', e.client_sale_id,
               'soldAt', to_char(e.sold_at AT TIME ZONE 'UTC', 'YYYY-MM-DD"T"HH24:MI:SS.US"Z"'),
               'total', e.total, 'lines', e.lines)),
       e.sold_at
FROM (SELECT gen_random_uuid() AS event_id, s.id AS sale_id, s.store_id, s.client_sale_id, s.sold_at,
             sum(l.quantity * l.unit_price) AS total,
             jsonb_agg(jsonb_build_object('productId', l.product_id, 'quantity', l.quantity,
                                          'unitPrice', l.unit_price) ORDER BY l.line_no) AS lines
      FROM sales s
      JOIN sale_lines l ON l.sale_id = s.id
      WHERE s.id IN (SELECT DISTINCT sale_id FROM seed_sale_lines)
      GROUP BY s.id, s.store_id, s.client_sale_id, s.sold_at) e;

INSERT INTO outbox (id, aggregate_id, event_type, payload, occurred_at)
SELECT e.event_id, e.lot_id, 'LotRegistered',
       jsonb_build_object(
           'eventId', e.event_id, 'schemaVersion', 1, 'eventType', 'LotRegistered',
           'storeId', e.store_id,
           'occurredAt', to_char(e.occurred_at AT TIME ZONE 'UTC', 'YYYY-MM-DD"T"HH24:MI:SS.US"Z"'),
           'payload', jsonb_build_object(
               'storeId', e.store_id, 'productId', e.product_id, 'lotId', e.lot_id,
               'expiresOn', to_char(e.expires_on, 'YYYY-MM-DD'),
               'remainingQuantity', e.remaining_quantity)),
       e.occurred_at
FROM (SELECT gen_random_uuid() AS event_id, l.id AS lot_id, p.store_id, l.product_id, l.expires_on,
             l.remaining_quantity, now() AS occurred_at
      FROM lots l
      JOIN products p ON p.id = l.product_id
      WHERE l.remaining_quantity > 0) e;
