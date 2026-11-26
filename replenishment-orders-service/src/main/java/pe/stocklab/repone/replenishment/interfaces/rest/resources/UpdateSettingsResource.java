package pe.stocklab.repone.replenishment.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record UpdateSettingsResource(
    @Schema(example = "7") @NotNull @Min(1) @Max(60) Integer coverageDays,
    @Schema(example = "1.5")
        @NotNull
        @DecimalMin("0")
        @DecimalMax("30")
        @Digits(integer = 2, fraction = 2)
        BigDecimal safetyDays,
    @Schema(description = "Opcional, FOUR_WEEK_AVERAGE por defecto") String policy) {}
