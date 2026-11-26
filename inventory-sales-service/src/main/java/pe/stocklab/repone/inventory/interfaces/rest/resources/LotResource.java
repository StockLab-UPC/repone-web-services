package pe.stocklab.repone.inventory.interfaces.rest.resources;

import java.time.LocalDate;
import java.util.UUID;

public record LotResource(
    UUID lotId,
    UUID productId,
    String productName,
    LocalDate expiresOn,
    int remainingQuantity,
    long daysToExpire) {}
