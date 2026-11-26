package pe.stocklab.repone.analytics.application.eventhandlers;

import java.util.UUID;

/** Fields of StoreRegistered (exchange repone.identity) that this service uses. */
public record StoreRegisteredPayload(UUID storeId, String name, String zone) {}
