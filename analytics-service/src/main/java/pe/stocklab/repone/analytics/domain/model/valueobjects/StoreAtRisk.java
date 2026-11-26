package pe.stocklab.repone.analytics.domain.model.valueobjects;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * A store that may run out of a product of the supplier.
 *
 * @param daysOfCover days the current stock lasts at the pace of the period; null when the product
 *     did not sell in the period
 */
public record StoreAtRisk(
    UUID storeId,
    String storeName,
    String zone,
    UUID productId,
    String productName,
    int stock,
    Integer reorderPoint,
    BigDecimal dailyUnits,
    BigDecimal daysOfCover) {}
