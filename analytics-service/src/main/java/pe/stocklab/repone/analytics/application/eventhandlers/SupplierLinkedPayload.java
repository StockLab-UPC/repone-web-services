package pe.stocklab.repone.analytics.application.eventhandlers;

import java.util.UUID;

/** Fields of SupplierLinked (exchange repone.supplier) that this service uses. */
public record SupplierLinkedPayload(UUID storeId, UUID supplierId, boolean authorized) {}
