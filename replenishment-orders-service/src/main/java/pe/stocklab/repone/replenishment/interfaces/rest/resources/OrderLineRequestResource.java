package pe.stocklab.repone.replenishment.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.util.UUID;

public record OrderLineRequestResource(
    @NotNull UUID productId,
    @Schema(example = "16") @NotNull @Positive @Max(100_000) Integer quantity) {}
