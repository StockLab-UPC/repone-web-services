package pe.stocklab.repone.replenishment.domain.model.valueobjects;

import java.math.BigDecimal;

/**
 * Facts a replenishment policy needs about one product.
 *
 * @param unitsSoldLastFourWeeks units sold in the four complete weeks before the current one
 * @param historyWeeks complete weeks since the first sale of the product
 * @param pendingQuantity units ordered to suppliers and not received yet
 * @param coverageDays days of demand the next purchase must cover
 * @param safetyDays extra days of demand kept as safety stock
 */
public record ReplenishmentInput(
    int unitsSoldLastFourWeeks,
    int historyWeeks,
    int stock,
    int pendingQuantity,
    int coverageDays,
    BigDecimal safetyDays) {}
