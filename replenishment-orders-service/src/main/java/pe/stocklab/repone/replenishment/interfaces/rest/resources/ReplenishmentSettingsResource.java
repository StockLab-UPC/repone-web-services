package pe.stocklab.repone.replenishment.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;

public record ReplenishmentSettingsResource(
    @Schema(description = "Días de venta que debe cubrir la compra", example = "7")
        int coverageDays,
    @Schema(description = "Días extra de stock de seguridad", example = "1.5")
        BigDecimal safetyDays,
    @Schema(example = "FOUR_WEEK_AVERAGE") String policy) {}
