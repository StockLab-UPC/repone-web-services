package pe.stocklab.repone.supplier.interfaces.rest.resources;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record PurchaseRequestResource(
    UUID orderId,
    UUID storeId,
    String storeName,
    String zone,
    String status,
    Instant issuedAt,
    Instant acceptedAt,
    BigDecimal total,
    List<PurchaseRequestLineResource> lines) {}
