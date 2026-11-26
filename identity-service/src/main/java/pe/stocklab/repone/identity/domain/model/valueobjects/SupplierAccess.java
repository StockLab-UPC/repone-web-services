package pe.stocklab.repone.identity.domain.model.valueobjects;

import java.util.UUID;

/** Supplier (distributor) a user works for, with the role it plays there. */
public record SupplierAccess(UUID supplierId, String name, SupplierRole role) {}
