package pe.stocklab.repone.replenishment.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public record AdjustSuggestionResource(
    @Schema(example = "20") @NotNull @PositiveOrZero @Max(100_000) Integer approvedQuantity) {}
