package pe.stocklab.repone.replenishment.domain.model.valueobjects;

import java.math.BigDecimal;

/** Result of a replenishment policy for one product. */
public record Suggestion(
    RecommendationStatus status, BigDecimal weeklyRate, int suggestedQuantity, int weeksMissing) {}
