package pe.stocklab.repone.identity.domain.model.valueobjects;

import java.util.UUID;

/** Store where a user has an active membership, with the role it plays there. */
public record StoreAccess(UUID storeId, String name, String zone, StoreRole role) {}
