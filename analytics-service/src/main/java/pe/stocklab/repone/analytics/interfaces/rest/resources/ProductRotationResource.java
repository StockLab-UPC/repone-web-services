package pe.stocklab.repone.analytics.interfaces.rest.resources;

import java.math.BigDecimal;

public record ProductRotationResource(
    String sku, String productName, int unitsSold, BigDecimal weeklyUnits) {}
