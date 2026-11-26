package pe.stocklab.repone.analytics.domain.model.views;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * One product of the supplier in one authorized store, with its current stock and what it sold
 * in the period. Store name, zone and stock are null until the events that carry them arrive.
 */
public record ProductSalesSnapshot(
    UUID storeId,
    String storeName,
    String zone,
    UUID productId,
    String sku,
    String productName,
    Integer stock,
    Integer reorderPoint,
    int unitsSold,
    BigDecimal revenue) {}
