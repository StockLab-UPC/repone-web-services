package pe.stocklab.repone.replenishment.domain.model.views;

import java.math.BigDecimal;
import java.util.UUID;
import pe.stocklab.repone.replenishment.domain.model.valueobjects.RecommendationStatus;

/** Suggestion of one product as the owner sees it (US07, US08, US09). */
public record RecommendationView(
    UUID productId,
    String productName,
    String sku,
    UUID supplierId,
    String supplierName,
    RecommendationStatus status,
    BigDecimal weeklyRate,
    int historyWeeks,
    int weeksMissing,
    int stock,
    int reorderPoint,
    int pendingQuantity,
    int suggestedQuantity,
    int approvedQuantity,
    boolean adjusted,
    String explanation) {}
