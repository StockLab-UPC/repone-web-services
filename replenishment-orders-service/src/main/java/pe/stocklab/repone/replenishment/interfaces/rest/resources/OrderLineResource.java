package pe.stocklab.repone.replenishment.interfaces.rest.resources;

import java.math.BigDecimal;
import java.util.UUID;

public record OrderLineResource(
    int lineNo,
    UUID productId,
    String productName,
    String sku,
    int quantity,
    int receivedQuantity,
    int pendingQuantity,
    BigDecimal priceSnapshot) {}
