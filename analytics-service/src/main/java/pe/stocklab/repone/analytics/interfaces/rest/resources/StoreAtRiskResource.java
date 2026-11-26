package pe.stocklab.repone.analytics.interfaces.rest.resources;

import java.math.BigDecimal;
import java.util.UUID;

public record StoreAtRiskResource(
    UUID storeId,
    String storeName,
    String zone,
    UUID productId,
    String productName,
    int stock,
    Integer reorderPoint,
    BigDecimal dailyUnits,
    BigDecimal daysOfCover) {}
