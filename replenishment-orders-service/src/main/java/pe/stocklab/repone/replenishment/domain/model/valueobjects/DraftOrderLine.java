package pe.stocklab.repone.replenishment.domain.model.valueobjects;

import java.math.BigDecimal;
import java.util.UUID;

/** Approved quantity of a product, with the catalog data copied into the order. */
public record DraftOrderLine(
    UUID productId, String productName, String sku, int quantity, BigDecimal price) {}
