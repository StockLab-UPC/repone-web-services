-- Distributor executive of the demo supplier "Distribuidora Lima Norte". Password: Repone2026!
INSERT INTO users (id, email, password_hash, full_name, active) VALUES
    ('00000000-0000-4000-8000-000000000003', 'carla.mendoza@limanorte.pe',
     '$2y$10$J.1joa5sGTYEwUWEid62OOKLJ/MZ3tE6ITHl.HE1x8K19CZeMmdU.', 'Carla Mendoza', TRUE);

INSERT INTO supplier_memberships (user_id, supplier_id, supplier_name, role) VALUES
    ('00000000-0000-4000-8000-000000000003', '20000000-0000-4000-8000-000000000201',
     'Distribuidora Lima Norte', 'EXECUTIVE');

-- StoreRegistered for the demo stores, so the other contexts learn their name and zone.
INSERT INTO outbox (id, aggregate_id, event_type, payload, occurred_at)
SELECT e.event_id,
       e.store_id,
       'StoreRegistered',
       jsonb_build_object(
           'eventId', e.event_id,
           'schemaVersion', 1,
           'eventType', 'StoreRegistered',
           'storeId', e.store_id,
           'occurredAt', to_char(now() AT TIME ZONE 'UTC', 'YYYY-MM-DD"T"HH24:MI:SS.US"Z"'),
           'payload', jsonb_build_object('storeId', e.store_id, 'name', e.name, 'zone', e.zone)),
       now()
FROM (SELECT gen_random_uuid() AS event_id, id AS store_id, name, zone FROM stores) e;
