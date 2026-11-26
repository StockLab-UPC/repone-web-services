package pe.stocklab.repone.inventory.interfaces.rest.resources;

import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record AssignSupplierResource(@NotNull UUID supplierId) {}
