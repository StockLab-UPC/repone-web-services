package pe.stocklab.repone.supplier.application.eventhandlers;

import java.util.UUID;

/** Fields of OrderCancelled (exchange repone.replenishment) that this service uses. */
public record OrderCancelledPayload(UUID storeId, UUID orderId, UUID supplierId) {}
