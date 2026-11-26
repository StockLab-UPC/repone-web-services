package pe.stocklab.repone.analytics.domain.model.valueobjects;

import java.math.BigDecimal;

/** Units of one product (same sku and name in every store) sold in the period. */
public record ProductRotation(
    String sku, String productName, int unitsSold, BigDecimal weeklyUnits) {}
