package pe.stocklab.repone.inventory.domain.model.events;

import java.util.UUID;

/** Published when the store says which supplier brings a product (US13). */
public record ProductSupplierAssigned(UUID storeId, UUID productId, UUID supplierId) {

  public static final String TYPE = "ProductSupplierAssigned";
}
