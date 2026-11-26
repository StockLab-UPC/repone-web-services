-- Sample suppliers for local environments.
-- Distribuidora Lima Norte is on the platform (executive: carla.mendoza@limanorte.pe) and both demo
-- stores authorized it. Mayorista Don Pepe is a supplier of Bodega Rosa outside the platform.
INSERT INTO suppliers (id, name, contact, phone, registered, owner_store_id, created_at, updated_at) VALUES
    ('20000000-0000-4000-8000-000000000201', 'Distribuidora Lima Norte', 'Carla Mendoza',
     '51987654321', TRUE, NULL, now(), now()),
    ('20000000-0000-4000-8000-000000000202', 'Mayorista Don Pepe', 'José Pérez',
     '51912345678', FALSE, '00000000-0000-4000-8000-000000000101', now(), now());

INSERT INTO supplier_stores (supplier_id, store_id, authorized, authorized_at, created_at, updated_at) VALUES
    ('20000000-0000-4000-8000-000000000201', '00000000-0000-4000-8000-000000000101', TRUE, now(), now(), now()),
    ('20000000-0000-4000-8000-000000000201', '00000000-0000-4000-8000-000000000102', TRUE, now(), now(), now()),
    ('20000000-0000-4000-8000-000000000202', '00000000-0000-4000-8000-000000000101', TRUE, now(), now(), now());

-- One SupplierLinked event per link, with the same envelope the service writes, so Inventory,
-- Replenishment and Analytics learn these links through RabbitMQ like any other.
INSERT INTO outbox (id, aggregate_id, event_type, payload, occurred_at, attempts)
SELECT e.event_id,
       s.id,
       'SupplierLinked',
       jsonb_build_object(
           'eventId', e.event_id,
           'schemaVersion', 1,
           'eventType', 'SupplierLinked',
           'storeId', l.store_id,
           'occurredAt', to_char(now() AT TIME ZONE 'UTC', 'YYYY-MM-DD"T"HH24:MI:SS.US"Z"'),
           'payload', jsonb_build_object(
               'storeId', l.store_id,
               'supplierId', s.id,
               'name', s.name,
               'contact', s.contact,
               'phone', s.phone,
               'registered', s.registered,
               'authorized', l.authorized)),
       now(),
       0
FROM (SELECT gen_random_uuid() AS event_id, supplier_id, store_id FROM supplier_stores) e
JOIN suppliers s ON s.id = e.supplier_id
JOIN supplier_stores l ON l.supplier_id = e.supplier_id AND l.store_id = e.store_id;
