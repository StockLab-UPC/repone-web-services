package pe.stocklab.repone.inventory.interfaces.rest.resources;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;

public record SyncSalesResource(
    @NotEmpty @Size(max = 100) List<@Valid @NotNull RegisterSaleResource> sales) {}
