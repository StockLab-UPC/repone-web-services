# Repone Web Services

Backend of **Repone**, the smart replenishment platform of **StockLab** for bodegas and minimarkets in Peru.
Course project of *Fundamentos de Arquitectura de Software* (UPC, 1ASI0657).

## Modules

| Module | Port | Responsibility | Stories |
|---|---|---|---|
| `api-gateway` | 8080 | Single entry point. Validates the JWT and routes by path prefix. | TS01 |
| `identity-service` | 8081 | Identity & Store Management: sign in, JWT, stores, memberships and distributor executives. | TS02 |
| `inventory-sales-service` | 8082 | Inventory & Sales: catalog, stock, lots, sales, offline sync, receipts. | US01–US06, US11, US16 |
| `replenishment-orders-service` | 8083 | Replenishment & Purchase Orders: rotation, suggestions, adjustments, alerts, orders. | US07–US10, US13–US16 |
| `supplier-distribution-service` | 8084 | Supplier & Distribution: suppliers, store portfolio, purchase requests. | US12, US18 |
| `analytics-service` | 8085 | Analytics: daily rotation by product and zone for distributors (CQRS read side). | US17 |
| `repone-shared` | — | Shared library: JWT, store and supplier membership filters, error format, domain supertypes, event envelope, outbox and idempotent consumer. | — |
| `*-db` | 5433–5437 | PostgreSQL 16, one database and one set of credentials per service. | — |
| `rabbitmq` | 5672 / 15672 | Broker of the integration events (topology in `infrastructure/rabbitmq`). | QA07 |

Each service follows four layers: `interfaces`, `application`, `domain` and `infrastructure`.
`docs/integration-contracts.md` lists every endpoint, event and business rule shared by the services.

## How the services talk

Requests from the apps go through the gateway. Between services there are no REST calls:
each service saves its events in its own `outbox` table, in the same transaction as the change,
and a publisher sends them to RabbitMQ. Consumers record the `eventId` in `processed_events`
in the same transaction as their update, so a repeated delivery changes nothing.

```
Inventory & Sales  --SaleRegistered, StockChanged, ProductRegistered, LotRegistered...-->  Replenishment, Analytics
Replenishment      --OrderSent, ReceiptConfirmed, OrderCancelled------------------------>  Supplier, Inventory
Supplier           --SupplierLinked, PurchaseRequestAccepted---------------------------->  Inventory, Replenishment, Analytics
Identity           --StoreRegistered----------------------------------------------------->  Supplier, Analytics
```

## Run with Docker Compose

```bash
git clone <repository-url> && cd repone-web-services
git checkout develop
cp .env.example .env            # then replace the passwords and the JWT secret
mvn clean package -DskipTests
docker compose up --build
```

- Gateway: http://localhost:8080 (set `GATEWAY_PORT` in `.env` if 8080 is taken)
- Swagger UI of each service: `http://localhost:808X/swagger-ui.html` (X from 1 to 5)
- RabbitMQ management: http://localhost:15672 (user and password from `.env`)

The local seeds load two stores, two suppliers, six weeks of sales and the integration events
that build the projections of the other services.

| User (password `Repone2026!`) | Role | Workspace |
|---|---|---|
| `rosa.quispe@repone.pe` | Store owner | Bodega Rosa (San Juan de Lurigancho) |
| `jorge.huaman@repone.pe` | Store owner | Minimarket Don Jorge (Comas) |
| `carla.mendoza@limanorte.pe` | Distributor executive | Distribuidora Lima Norte |

The Postman collection in `postman/` signs in and stores the token for the other requests.

## Business rules worth knowing

- **Weekly rate (US07):** units sold in the four complete weeks before the current one, divided by 4.
  With fewer than four weeks of sales the product is still *learning*.
- **Suggested quantity (US08):** `ceil(max(0, demand of the coverage days + safety stock − stock − units already ordered))`.
  The policy sits behind the `ReplenishmentPolicy` interface (Strategy), so it can change without touching the API.
- **Isolation (ADR01, ADR02):** every service checks the store or supplier of the path against the token
  and answers `404` (never `403`) when it does not belong to the user.
- **Idempotency:** sales by `(storeId, clientSaleId)`, receipts by `receiptId`, events by `eventId`.

Every error uses the same body: `{ "code", "message", "correlationId" }`.

## Tests

```bash
mvn test
```

Runs the unit tests (JUnit 5 and Mockito) and the acceptance tests written in Gherkin
(`*/src/test/resources/features`). The acceptance tests start PostgreSQL with Testcontainers,
so Docker must be running. Events are fed to the consumers directly, so no broker is needed.

## Conventions

- GitFlow: `main`, `develop`, `feature/<service>-<description>`, `release/v<semver>`, `hotfix/<description>`.
- Conventional Commits in English: `feat(inventory): ...`, `test(inventory): ...`, `docs(identity): ...`.
- Google Java Style Guide. JSON fields in `lowerCamelCase`, tables and columns in `snake_case`.

## Web-only final scope

The Vue portal is the only client (including point of sale). No Flutter, offline queue or mobile push is required. Legacy batch sales sync is retained for API compatibility only. Device registration and FCM were removed; alerts persist in the service and appear in the web portal. For US16 the order keeps its previous state until Inventory publishes ReceiptApplied; check the receipt status in the order details.
