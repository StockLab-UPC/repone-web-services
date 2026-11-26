package pe.stocklab.repone.replenishment.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.util.UUID;

public record RecommendationResource(
    UUID productId,
    String productName,
    String sku,
    UUID supplierId,
    String supplierName,
    @Schema(description = "READY o LEARNING", example = "READY") String status,
    @Schema(description = "Unidades vendidas por semana", example = "28.0") BigDecimal weeklyRate,
    int historyWeeks,
    int weeksMissing,
    int stock,
    int reorderPoint,
    @Schema(description = "Unidades pedidas que todavía no llegan") int pendingQuantity,
    int suggestedQuantity,
    @Schema(description = "La sugerida, o la que puso el dueño si la cambió")
        int approvedQuantity,
    boolean adjusted,
    @Schema(example = "Vende 28 por semana · le quedan 10") String explanation) {}
