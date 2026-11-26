package pe.stocklab.repone.replenishment.interfaces.rest.resources;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record OrderSummaryResource(
    UUID id,
    UUID supplierId,
    String supplierName,
    String status,
    Instant createdAt,
    Instant issuedAt,
    Instant acceptedAt,
    BigDecimal total,
    int lineCount) {}
