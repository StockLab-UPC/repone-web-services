package pe.stocklab.repone.inventory.domain.model.events;

import java.math.BigDecimal;
import java.util.UUID;

/** Published when a product enters the catalog, so other contexts know its name and price. */
public record ProductRegistered(
    UUID storeId,
    UUID productId,
    String sku,
    String barcode,
    String name,
    BigDecimal price,
    int quantity,
    int reorderPoint,
    UUID supplierId) {

  public static final String TYPE = "ProductRegistered";
}
