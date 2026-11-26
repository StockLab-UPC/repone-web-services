package pe.stocklab.repone.analytics.domain.model.valueobjects;

import java.math.BigDecimal;

/** Units of the supplier's products sold in one zone during the period. */
public record ZoneRotation(
    String zone, int stores, int unitsSold, BigDecimal revenue, BigDecimal weeklyUnits) {}
