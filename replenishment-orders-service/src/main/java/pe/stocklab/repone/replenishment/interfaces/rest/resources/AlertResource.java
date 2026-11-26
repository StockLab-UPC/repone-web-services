package pe.stocklab.repone.replenishment.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;
import java.util.UUID;

public record AlertResource(
    UUID id,
    @Schema(description = "LOW_STOCK o EXPIRING") String type,
    UUID productId,
    String productName,
    @Schema(example = "Aceite Primor 1L se está acabando: quedan 4") String message,
    Instant createdAt,
    Instant readAt) {}
