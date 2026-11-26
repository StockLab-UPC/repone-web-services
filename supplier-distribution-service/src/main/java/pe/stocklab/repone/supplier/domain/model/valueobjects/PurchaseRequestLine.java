package pe.stocklab.repone.supplier.domain.model.valueobjects;

import java.math.BigDecimal;
import java.util.UUID;

/** Product and units of one line of the order, with the price the store saw when it sent it. */
public record PurchaseRequestLine(
    int lineNo,
    UUID productId,
    String productName,
    String sku,
    int quantity,
    BigDecimal priceSnapshot) {}
