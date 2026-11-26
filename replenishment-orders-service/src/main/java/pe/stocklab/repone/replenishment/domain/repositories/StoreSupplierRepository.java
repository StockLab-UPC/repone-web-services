package pe.stocklab.repone.replenishment.domain.repositories;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import pe.stocklab.repone.replenishment.domain.model.projections.StoreSupplier;

public interface StoreSupplierRepository {

  Optional<StoreSupplier> find(UUID storeId, UUID supplierId);

  List<StoreSupplier> findAllByStoreId(UUID storeId);

  StoreSupplier save(StoreSupplier supplier);
}
