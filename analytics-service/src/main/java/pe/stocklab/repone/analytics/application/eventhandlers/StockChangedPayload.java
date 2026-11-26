package pe.stocklab.repone.analytics.application.eventhandlers;

import java.util.UUID;

/** Fields of StockChanged (exchange repone.inventory) that this service uses. */
public record StockChangedPayload(UUID storeId, UUID productId, int quantity, int reorderPoint) {}
