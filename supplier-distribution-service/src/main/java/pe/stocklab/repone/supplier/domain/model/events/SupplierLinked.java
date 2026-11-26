package pe.stocklab.repone.supplier.domain.model.events;

import java.util.UUID;
import pe.stocklab.repone.supplier.domain.model.aggregates.Supplier;
import pe.stocklab.repone.supplier.domain.model.entities.SupplierStoreLink;

/**
 * Published when a store registers or authorizes a supplier, so Inventory can assign it to
 * products, Replenishment can address orders to it and Analytics knows its portfolio.
 */
public record SupplierLinked(
    UUID storeId,
    UUID supplierId,
    String name,
    String contact,
    String phone,
    boolean registered,
    boolean authorized) {

  public static final String TYPE = "SupplierLinked";

  public static SupplierLinked of(Supplier supplier, SupplierStoreLink link) {
    return new SupplierLinked(
        link.getStoreId(),
        supplier.getId(),
        supplier.getName(),
        supplier.getContact(),
        supplier.getPhone(),
        supplier.isRegistered(),
        link.isAuthorized());
  }
}
