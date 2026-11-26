package pe.stocklab.repone.replenishment.domain.model.views;

import pe.stocklab.repone.replenishment.domain.model.aggregates.Order;
import pe.stocklab.repone.replenishment.domain.model.projections.StoreSupplier;

/** An order with the current data of its supplier. */
public record OrderDetails(Order order, String supplierName, boolean supplierRegistered) {

  /** The supplier may be unknown yet if its SupplierLinked event did not arrive. */
  public static OrderDetails of(Order order, StoreSupplier supplier) {
    return new OrderDetails(
        order,
        supplier == null ? order.getSupplierName() : supplier.getName(),
        supplier != null && supplier.receivesOrdersOnPlatform());
  }
}
