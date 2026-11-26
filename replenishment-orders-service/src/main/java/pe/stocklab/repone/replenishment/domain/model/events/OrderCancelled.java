package pe.stocklab.repone.replenishment.domain.model.events;

import java.util.UUID;

/** Published when an issued order is cancelled, so the supplier stops preparing it. */
public record OrderCancelled(UUID storeId, UUID orderId, UUID supplierId) {

  public static final String TYPE = "OrderCancelled";
}
