package pe.stocklab.repone.analytics.application.eventhandlers;

import java.util.UUID;

/** Fields of ProductSupplierAssigned (exchange repone.inventory) that this service uses. */
public record ProductSupplierAssignedPayload(UUID storeId, UUID productId, UUID supplierId) {}
