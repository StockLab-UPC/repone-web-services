package pe.stocklab.repone.inventory.domain.model.events;

import java.time.LocalDate;
import java.util.UUID;
import pe.stocklab.repone.inventory.domain.model.entities.Lot;

/** Published when a lot with an expiration date is registered (US11). */
public record LotRegistered(
    UUID storeId, UUID productId, UUID lotId, LocalDate expiresOn, int remainingQuantity) {

  public static final String TYPE = "LotRegistered";

  public static LotRegistered of(UUID storeId, Lot lot) {
    return new LotRegistered(
        storeId, lot.getProductId(), lot.getId(), lot.getExpiresOn(), lot.getRemainingQuantity());
  }
}
