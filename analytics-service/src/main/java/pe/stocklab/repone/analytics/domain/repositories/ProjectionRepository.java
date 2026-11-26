package pe.stocklab.repone.analytics.domain.repositories;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Writes the read model of Analytics from the events of the other contexts. Every method is an
 * upsert, so an event that arrives before the one that creates the row still leaves its data.
 */
public interface ProjectionRepository {

  void saveStore(UUID storeId, String name, String zone);

  void saveProduct(
      UUID storeId,
      UUID productId,
      String sku,
      String name,
      UUID supplierId,
      Integer stock,
      Integer reorderPoint);

  void assignSupplier(UUID storeId, UUID productId, UUID supplierId);

  void saveStock(UUID storeId, UUID productId, int quantity, int reorderPoint);

  void saveSupplierStore(UUID supplierId, UUID storeId, boolean authorized);

  /** Adds the units and revenue of a sale line to the day of the product in the store. */
  void addSale(UUID storeId, UUID productId, LocalDate businessDate, int units, BigDecimal revenue);
}
