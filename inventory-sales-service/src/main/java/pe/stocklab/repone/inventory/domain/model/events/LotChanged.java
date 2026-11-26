package pe.stocklab.repone.inventory.domain.model.events;

import java.time.LocalDate;
import java.util.UUID;
import pe.stocklab.repone.inventory.domain.model.entities.Lot;

/** Published when a sale takes units from a lot. */
public record LotChanged(
    UUID storeId, UUID productId, UUID lotId, LocalDate expiresOn, int remainingQuantity) {

  public static final String TYPE = "LotChanged";

  public static LotChanged of(UUID storeId, Lot lot) {
    return new LotChanged(
        storeId, lot.getProductId(), lot.getId(), lot.getExpiresOn(), lot.getRemainingQuantity());
  }
}
