package pe.stocklab.repone.supplier.interfaces.rest.resources;

import java.math.BigDecimal;
import java.util.UUID;

public record PurchaseRequestLineResource(
    int lineNo,
    UUID productId,
    String productName,
    String sku,
    int quantity,
    BigDecimal priceSnapshot) {}
