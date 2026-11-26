package pe.stocklab.repone.inventory.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record RegisterProductResource(
    @Schema(example = "LG-400") @NotBlank @Size(max = 60) String sku,
    @Schema(example = "7751271001234") @Size(max = 80) String barcode,
    @Schema(example = "Leche Gloria 400g") @NotBlank @Size(max = 150) String name,
    @Schema(example = "4.20") @NotNull @DecimalMin("0.00") @Digits(integer = 10, fraction = 2)
        BigDecimal price,
    @Schema(example = "24") @NotNull @Min(0) Integer initialStock,
    @Schema(example = "6") @NotNull @Min(0) Integer reorderPoint) {}
