package pe.stocklab.repone.inventory.interfaces.rest.resources;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.time.LocalDate;

public record RegisterLotResource(
    @NotNull @FutureOrPresent LocalDate expiresOn, @NotNull @Positive Integer quantity) {}
