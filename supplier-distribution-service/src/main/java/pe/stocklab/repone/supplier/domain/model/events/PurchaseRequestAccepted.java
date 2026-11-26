package pe.stocklab.repone.supplier.domain.model.events;

import java.time.Instant;
import java.util.UUID;

/** Published when a distributor accepts an order, so the store sees it as accepted (US18). */
public record PurchaseRequestAccepted(
    UUID storeId, UUID orderId, UUID supplierId, Instant acceptedAt) {

  public static final String TYPE = "PurchaseRequestAccepted";
}
