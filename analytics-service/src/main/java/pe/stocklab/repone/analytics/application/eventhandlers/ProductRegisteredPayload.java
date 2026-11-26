package pe.stocklab.repone.analytics.application.eventhandlers;

import java.util.UUID;

/** Fields of ProductRegistered (exchange repone.inventory) that this service uses. */
public record ProductRegisteredPayload(
    UUID storeId,
    UUID productId,
    String sku,
    String name,
    Integer quantity,
    Integer reorderPoint,
    UUID supplierId) {}
