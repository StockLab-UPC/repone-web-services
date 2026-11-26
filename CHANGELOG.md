# Changelog

All notable changes follow [Semantic Versioning](https://semver.org/).

## [Unreleased]

Web-only final candidate (includes Sprint 3).

- Correct US16: pending receipt, transactional ReceiptApplied acknowledgement, idempotent order confirmation.
- Web-only scope: online sales and in-portal alerts; device registration and Firebase removed; legacy batch sync retained for compatibility.

### Added
- identity-service: distributor executives (`GET /api/v1/me/suppliers`), suppliers in the token and StoreRegistered events.
- inventory-sales-service: supplier of each product (US13), receipts applied once per receiptId (US16) and the ProductSupplierAssigned event.
- replenishment-orders-service: purchase orders per supplier, sending by platform or WhatsApp, history and receipts (US13–US16).
- supplier-distribution-service: suppliers of the store and distributor directory (US12), purchase requests and acceptance for distributors (US18).
- analytics-service: rotation by zone and stores at risk for distributors (US17).
- Gateway routes and Docker Compose services for the supplier and analytics contexts.
- Postman collection `postman/repone-sprint-3.postman_collection.json`.

## [0.2.0]

Sprint 2.

### Added
- RabbitMQ broker with the topology in `infrastructure/rabbitmq/definitions.json` and a shared outbox publisher and idempotent consumer in repone-shared.
- inventory-sales-service: catalog import from Excel or CSV with errors per row (US01), offline sales sync (US04), daily summary (US06), lots with expiration and FEFO consumption (US11), ProductRegistered, LotRegistered and LotChanged events.
- replenishment-orders-service: weekly rate and learning state (US07), explained suggestions with the ReplenishmentPolicy strategy (US08), adjustments (US09), low stock and expiring alerts with push adapter (US10, US11).
- Gateway routes and Docker Compose services for replenishment and RabbitMQ, demo seeds with six weeks of sales.
- Postman collection `postman/repone-sprint-2.postman_collection.json` with the sample file `postman/catalogo-ejemplo.csv`.

## [0.1.0] - 2026-11-05

Sprint 1.

### Added
- API Gateway with JWT validation and routing by path prefix.
- repone-shared: JWT and store membership filters, standard error response, domain supertypes and event envelope.
- identity-service: sign in (`POST /api/v1/auth/sessions`) and stores of the user (`GET /api/v1/me/stores`).
- inventory-sales-service: register product (US02), inventory with low stock flag (US03), product search (US05) and register sale with idempotent retries (US04).
- Transactional outbox with the SaleRegistered and StockChanged events.
- Unit tests and Cucumber acceptance tests.
- OpenAPI documentation with Swagger UI and Docker Compose deployment.
