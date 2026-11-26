package pe.stocklab.repone.supplier.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.util.UUID;

/**
 * Either platformSupplierId, to link a distributor registered on Repone, or the name, contact and
 * phone of a supplier that is not on the platform.
 */
public record RegisterSupplierResource(
    @Schema(example = "Mayorista Don Pepe") @Size(max = 150) String name,
    @Schema(example = "José Pérez") @Size(max = 150) String contact,
    @Schema(example = "51912345678", description = "Con código de país, para enviar por WhatsApp")
        @Pattern(regexp = "^[0-9+ ()-]{6,30}$")
        String phone,
    @Schema(example = "20000000-0000-4000-8000-000000000201") UUID platformSupplierId) {}
