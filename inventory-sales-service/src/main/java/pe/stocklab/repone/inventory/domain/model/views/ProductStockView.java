package pe.stocklab.repone.inventory.domain.model.views;

import java.math.BigDecimal;
import java.util.UUID;

/** Read model of a product with its current stock and usual supplier (US03, US05, US13). */
public record ProductStockView(
    UUID id,
    String sku,
    String barcode,
    String name,
    BigDecimal price,
    Integer quantity,
    Integer reorderPoint,
    UUID supplierId) {

  public boolean lowStock() {
    return quantity <= reorderPoint;
  }
}
