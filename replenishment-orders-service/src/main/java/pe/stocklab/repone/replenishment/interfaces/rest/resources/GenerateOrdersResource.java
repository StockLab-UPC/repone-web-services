package pe.stocklab.repone.replenishment.interfaces.rest.resources;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;

public record GenerateOrdersResource(
    @NotEmpty @Size(max = 200) List<@Valid @NotNull OrderLineRequestResource> lines) {}
