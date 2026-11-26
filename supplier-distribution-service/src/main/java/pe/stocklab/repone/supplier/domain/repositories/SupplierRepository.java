package pe.stocklab.repone.supplier.domain.repositories;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import pe.stocklab.repone.supplier.domain.model.aggregates.Supplier;

public interface SupplierRepository {

  Supplier save(Supplier supplier);

  Optional<Supplier> findById(UUID supplierId);

  /** Registered distributors that the store has not linked yet. */
  List<Supplier> findRegisteredNotLinkedTo(UUID storeId);

  /** Whether the store already works with a supplier of that name (ignoring case). */
  boolean existsLinkedWithName(UUID storeId, String name);
}
