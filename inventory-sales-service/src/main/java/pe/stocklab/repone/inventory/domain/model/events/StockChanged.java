package pe.stocklab.repone.inventory.domain.model.events;

import java.util.UUID;
import pe.stocklab.repone.inventory.domain.model.entities.Stock;
import pe.stocklab.repone.inventory.domain.model.valueobjects.MovementReason;

/** Published every time the quantity of a product changes. */
public record StockChanged(
    UUID storeId,
    UUID productId,
    int quantity,
    int reorderPoint,
    boolean lowStock,
    MovementReason reason) {

  public static final String TYPE = "StockChanged";

  public static StockChanged of(UUID storeId, Stock stock, MovementReason reason) {
    return new StockChanged(
        storeId,
        stock.getProductId(),
        stock.getQuantity(),
        stock.getReorderPoint(),
        stock.isLow(),
        reason);
  }
}
