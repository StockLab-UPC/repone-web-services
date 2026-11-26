package pe.stocklab.repone.inventory.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import java.util.UUID;

public record SaleLineResource(
    @NotNull UUID productId,
    @Schema(example = "2") @NotNull @Positive Integer quantity,
    @Schema(example = "4.20") @NotNull @DecimalMin("0.00") @Digits(integer = 10, fraction = 2)
        BigDecimal unitPrice) {}
