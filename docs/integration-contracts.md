# Repone integration contracts

Single reference for the REST APIs and the integration events shared by the microservices,
the web portal and the mobile app. Field names are lowerCamelCase in JSON.

## Services, ports and databases

| Service | Port | Database (host port) | Publishes to exchange | Consumes from queue |
|---|---|---|---|---|
| api-gateway | 8080 (8088 locally) | - | - | - |
| identity-service | 8081 | identity (5433) | `repone.identity` | - |
| inventory-sales-service | 8082 | inventory (5434) | `repone.inventory` | `inventory-sales.events` |
| replenishment-orders-service | 8083 | replenishment (5435) | `repone.replenishment` | `replenishment-orders.events` |
| supplier-distribution-service | 8084 | supplier (5436) | `repone.supplier` | `supplier-distribution.events` |
| analytics-service | 8085 | analytics (5437) | - | `analytics.events` |

RabbitMQ topology (exchanges, queues, bindings, dead letter) lives in
`infrastructure/rabbitmq/definitions.json` and is loaded by the `rabbitmq-topology` container
before any service starts. Services never declare queues; producers declare their own exchange.

## Messaging conventions

- Events are stored in the producer's `outbox` table in the same transaction as the change
  (`OutboxWriter` from repone-shared, or the JPA outbox of inventory) and sent by
  `OutboxPublisher` with the event type as routing key.
- Every message body is the JSON of `EventEnvelope`:
  `{"eventId", "schemaVersion", "eventType", "storeId", "occurredAt", "payload"}`.
  `occurredAt` and other instants are ISO-8601 strings, dates are `YYYY-MM-DD`, money is a number.
- Consumers read with `IntegrationEventReader` (tolerant reader: unknown fields are ignored),
  and call `ProcessedEvents.markProcessed(eventId, eventType)` inside the transaction that
  updates their projection. If it returns false the event was already applied.
- A `@RabbitListener` only delegates to an application class (`*EventHandler`), so acceptance
  tests call the handler directly and do not need a broker.
- Consumer DDL:

```sql
CREATE TABLE processed_events (
    event_id     UUID PRIMARY KEY,
    event_type   VARCHAR(100) NOT NULL,
    processed_at TIMESTAMPTZ  NOT NULL
);
```

- Producer DDL (same as inventory): `outbox(id UUID PK, aggregate_id UUID, event_type
  VARCHAR(100), payload JSONB, occurred_at TIMESTAMPTZ, published_at TIMESTAMPTZ NULL,
  attempts INTEGER DEFAULT 0)` with a partial index on pending rows.
- application.yml of a service that uses RabbitMQ:

```yaml
spring:
  rabbitmq:
    host: ${SPRING_RABBITMQ_HOST:localhost}
    publisher-confirm-type: simple
    listener:
      simple:
        default-requeue-rejected: false
        retry:
          enabled: true
          max-attempts: 5
repone:
  messaging:
    exchange: repone.<context>      # only producers
    outbox:
      enabled: ${OUTBOX_ENABLED:true}
```

  Tests set `repone.messaging.outbox.enabled=false` and
  `spring.rabbitmq.listener.simple.auto-startup=false`.

## Events

### repone.identity

| Type | Payload |
|---|---|
| `StoreRegistered` | `storeId`, `name`, `zone` |

### repone.inventory

| Type | Payload |
|---|---|
| `ProductRegistered` | `storeId`, `productId`, `sku`, `barcode`, `name`, `price`, `quantity`, `reorderPoint`, `supplierId` (nullable) |
| `ProductSupplierAssigned` | `storeId`, `productId`, `supplierId` |
| `StockChanged` | `storeId`, `productId`, `quantity`, `reorderPoint`, `lowStock`, `reason` (`INITIAL_STOCK`, `SALE`, `RECEIPT`) |
| `SaleRegistered` | `saleId`, `storeId`, `clientSaleId`, `soldAt`, `total`, `lines[]` (`productId`, `quantity`, `unitPrice`) |
| `LotRegistered` | `storeId`, `productId`, `lotId`, `expiresOn`, `remainingQuantity` |
| `LotChanged` | `storeId`, `productId`, `lotId`, `expiresOn`, `remainingQuantity` |

### repone.replenishment

| Type | Payload |
|---|---|
| `OrderSent` | `storeId`, `orderId`, `supplierId`, `issuedAt`, `total`, `lines[]` (`lineNo`, `productId`, `productName`, `sku`, `quantity`, `priceSnapshot`) |
| `OrderCancelled` | `storeId`, `orderId`, `supplierId` |
| `ReceiptApplied` | `storeId`, `orderId`, `receiptId` (Inventory confirms committed stock movement) |
| `ReceiptConfirmed` | `storeId`, `orderId`, `receiptId`, `receivedAt`, `lines[]` (`productId`, `quantity`) |

### repone.supplier

| Type | Payload |
|---|---|
| `SupplierLinked` | `storeId`, `supplierId`, `name`, `contact`, `phone`, `registered`, `authorized` |
| `PurchaseRequestAccepted` | `storeId`, `orderId`, `supplierId`, `acceptedAt` |

## Security

- Store routes `/api/v1/stores/{storeId}/...` need a membership in the store (JWT claim
  `stores`), supplier routes `/api/v1/suppliers/{supplierId}/...` need the supplier in the JWT
  claim `suppliers`. Both answer 404 `RESOURCE_NOT_FOUND` otherwise (ADR01, ADR02); the filters
  in repone-shared do it, controllers do not repeat it.
- Errors always use `{code, message, correlationId}`. Messages are in Spanish for the user.

## Demo data (local seeds)

| What | Id | Notes |
|---|---|---|
| Rosa Quispe (store owner) | `00000000-0000-4000-8000-000000000001` | rosa.quispe@repone.pe / Repone2026! |
| Jorge Huamán (store owner) | `00000000-0000-4000-8000-000000000002` | jorge.huaman@repone.pe / Repone2026! |
| Carla Mendoza (distributor executive) | `00000000-0000-4000-8000-000000000003` | carla.mendoza@limanorte.pe / Repone2026! |
| Bodega Rosa | `00000000-0000-4000-8000-000000000101` | zone San Juan de Lurigancho |
| Minimarket Don Jorge | `00000000-0000-4000-8000-000000000102` | zone Comas |
| Distribuidora Lima Norte | `20000000-0000-4000-8000-000000000201` | registered on the platform, linked and authorized by both stores |
| Mayorista Don Pepe | `20000000-0000-4000-8000-000000000202` | not registered (orders go by WhatsApp), linked to Bodega Rosa, phone 51912345678 |

Seeded events reach every projection through the normal pipeline: identity seeds
`StoreRegistered`, supplier seeds `SupplierLinked`, inventory seeds `ProductRegistered`,
`ProductSupplierAssigned`, `StockChanged`, `LotRegistered` and six weeks of `SaleRegistered`.

## REST APIs

### identity-service

- `POST /api/v1/auth/sessions` `{email, password}` → 201 `{token, tokenType, expiresAt, user{id, email, fullName}, stores[{id, name, zone, role}], suppliers[{id, name, role}]}`
- `GET /api/v1/me/stores` → `[{id, name, zone, role}]`
- `GET /api/v1/me/suppliers` → `[{id, name, role}]` (role `EXECUTIVE`)

### inventory-sales-service

- `POST /api/v1/stores/{storeId}/products` (US02) and `GET /api/v1/stores/{storeId}/products?query&page&size` (US03, US05). Products include `supplierId`.
- `POST /api/v1/stores/{storeId}/products/imports` (US01), multipart `file` (.xlsx or .csv) with columns `nombre, sku, codigo_barras, precio, stock_inicial, punto_reorden` → 200 `{processed, created, failed, errors[{row, message}]}`
- `PUT /api/v1/stores/{storeId}/products/{productId}/supplier` `{supplierId}` → 200 product; 404 `SUPPLIER_NOT_FOUND` if the supplier is not linked to the store
- `POST /api/v1/stores/{storeId}/products/{productId}/lots` `{expiresOn, quantity}` (US11) → 201 lot
- `GET /api/v1/stores/{storeId}/lots?expiringWithinDays=30` → `[{lotId, productId, productName, expiresOn, remainingQuantity, daysToExpire}]`
- `POST /api/v1/stores/{storeId}/sales` (US04), `POST /api/v1/stores/{storeId}/sales/sync` (offline queue)
- `GET /api/v1/stores/{storeId}/sales/summary?date=YYYY-MM-DD` (US06, Lima time) → `{date, salesCount, unitsSold, total}`

### replenishment-orders-service

Rules: weekly rate = units sold in the four complete weeks (Monday to Sunday, Lima time) before
the current week, divided by 4. Fewer than four weeks since the first sale → `LEARNING`.
Suggested = ceil(max(0, rate/7 × coverageDays + rate/7 × safetyDays − stock − pending)), where
pending = ordered − received of orders in `SENT`, `ACCEPTED` or `PARTIALLY_RECEIVED`.
Example of the report: 28 per week, coverage 7 days, safety 1.5 days, stock 10, pending 8 → 16.

- `GET /api/v1/stores/{storeId}/recommendations?all=false` (US07, US08) → `[{productId, productName, sku, supplierId, supplierName, status (READY|LEARNING), weeklyRate, historyWeeks, weeksMissing, stock, reorderPoint, pendingQuantity, suggestedQuantity, approvedQuantity, adjusted, explanation}]`. Without `all` it lists products with a suggestion above zero, products still learning and products at or below their reorder point. `explanation` examples: "Vende 28 por semana · le quedan 10", "Usted lo cambió · sugerido 16", "Aprendiendo · faltan 2 semanas de ventas".
- `PUT /api/v1/stores/{storeId}/recommendations/{productId}/adjustment` `{approvedQuantity}` (US09) → 200 recommendation; `DELETE` same path → 204 (back to the suggestion)
- `GET|PUT /api/v1/stores/{storeId}/replenishment-settings` → `{coverageDays, safetyDays, policy}` (defaults 7, 1.5, `FOUR_WEEK_AVERAGE`)
- `GET /api/v1/stores/{storeId}/alerts?status=unread|all` (US10, US11) → `[{id, type (LOW_STOCK|EXPIRING), productId, productName, message, createdAt, readAt}]`
- `POST /api/v1/stores/{storeId}/alerts/{alertId}/read` → 204
- `POST /api/v1/stores/{storeId}/orders` `{lines[{productId, quantity}]}` (US13) → 201 `[order]`, one `DRAFT` order per supplier; 422 `PRODUCTS_WITHOUT_SUPPLIER` naming the products
- `GET /api/v1/stores/{storeId}/orders?status=` (US15) → `[{id, supplierId, supplierName, status, createdAt, issuedAt, acceptedAt, total, lineCount}]`
- `GET /api/v1/stores/{storeId}/orders/{orderId}` → `{id, supplierId, supplierName, supplierRegistered, status, createdAt, issuedAt, acceptedAt, total, lines[{lineNo, productId, productName, sku, quantity, receivedQuantity, pendingQuantity, priceSnapshot}], receipts[{receiptId, receivedAt, status (PENDING|CONFIRMED), lines[{productId, quantity}]}]}`
- `POST /api/v1/stores/{storeId}/orders/{orderId}/sending` (US14) → 200 `{order, channel (PLATFORM|WHATSAPP), whatsappUrl, message}`
- `POST /api/v1/stores/{storeId}/orders/{orderId}/receipts` `{receiptId, lines[{productId, quantity}]}` (US16) → 201 order (200 when the receiptId was already applied); 409 `RECEIPT_EXCEEDS_PENDING`, 409 `ORDER_NOT_RECEIVABLE`
- `POST /api/v1/stores/{storeId}/orders/{orderId}/cancellation` → 200 order; 409 `ORDER_NOT_CANCELLABLE`

Order states: `DRAFT → SENT → ACCEPTED → PARTIALLY_RECEIVED → RECEIVED`, and `DRAFT|SENT|ACCEPTED → CANCELLED` while nothing was received.

### supplier-distribution-service

- `POST /api/v1/stores/{storeId}/suppliers` (US12) `{name, contact, phone}` creates a supplier of the store that is not on the platform, or `{platformSupplierId}` links and authorizes a registered distributor → 201 `{id, name, contact, phone, registered, authorized}`; 409 `SUPPLIER_ALREADY_LINKED`
- `GET /api/v1/stores/{storeId}/suppliers` → suppliers of the store
- `GET /api/v1/stores/{storeId}/supplier-directory` → `[{id, name, contact}]` registered distributors not linked yet
- `GET /api/v1/suppliers/{supplierId}` → `{id, name, contact, phone, registered}`
- `GET /api/v1/suppliers/{supplierId}/stores` → `[{storeId, name, zone, authorizedAt}]`
- `GET /api/v1/suppliers/{supplierId}/purchase-requests?status=PENDING|ACCEPTED` (US18) → `[{orderId, storeId, storeName, zone, status, issuedAt, acceptedAt, total, lines[{lineNo, productId, productName, sku, quantity, priceSnapshot}]}]`
- `POST /api/v1/suppliers/{supplierId}/purchase-requests/{orderId}/acceptance` → 200 purchase request (idempotent)

### analytics-service

- `GET /api/v1/suppliers/{supplierId}/rotation?weeks=4` (US17) → `{supplierId, from, to, weeks, zones[{zone, stores, unitsSold, revenue, weeklyUnits}], products[{sku, productName, unitsSold, weeklyUnits}], storesAtRisk[{storeId, storeName, zone, productId, productName, stock, reorderPoint, dailyUnits, daysOfCover}]}`. Only stores that authorized the supplier and products assigned to it; `storesAtRisk` sorted by `daysOfCover` ascending.

## Web-only release

US04 is online via POST /sales; US05 uses keyboard-wedge USB barcode readers or manual search. Legacy /sales/sync remains for API compatibility but is not used or required by the portal. Device registration and FCM were removed; persistent alerts are shown in the portal. ReceiptConfirmed creates a pending receipt; Inventory commits stock and publishes ReceiptApplied through its outbox. Only after that event does Replenishment update received quantities and order state. A second receipt is blocked while one is pending (409 RECEIPT_PENDING). Duplicate receipt IDs and acknowledgements are idempotent.
