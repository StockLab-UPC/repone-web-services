package pe.stocklab.repone.replenishment.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record OrderResource(
    UUID id,
    UUID supplierId,
    String supplierName,
    @Schema(description = "El proveedor recibe el pedido en su panel de Repone")
        boolean supplierRegistered,
    @Schema(example = "SENT") String status,
    Instant createdAt,
    Instant issuedAt,
    Instant acceptedAt,
    BigDecimal total,
    List<OrderLineResource> lines,
    List<ReceiptResource> receipts) {}
