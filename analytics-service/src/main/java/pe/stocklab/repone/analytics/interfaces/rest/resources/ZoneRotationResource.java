package pe.stocklab.repone.analytics.interfaces.rest.resources;

import java.math.BigDecimal;

public record ZoneRotationResource(
    String zone, int stores, int unitsSold, BigDecimal revenue, BigDecimal weeklyUnits) {}
