package pe.stocklab.repone.inventory.domain.repositories;

import java.util.Optional;
import pe.stocklab.repone.inventory.domain.model.entities.StoreSupplier;
import pe.stocklab.repone.inventory.domain.model.valueobjects.StoreSupplierId;

public interface StoreSupplierRepository {

  Optional<StoreSupplier> findById(StoreSupplierId id);

  StoreSupplier save(StoreSupplier storeSupplier);
}
