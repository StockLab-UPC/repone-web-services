package pe.stocklab.repone.inventory.infrastructure.persistence.jpa;

import java.util.Optional;
import org.springframework.stereotype.Repository;
import pe.stocklab.repone.inventory.domain.model.entities.StoreSupplier;
import pe.stocklab.repone.inventory.domain.model.valueobjects.StoreSupplierId;
import pe.stocklab.repone.inventory.domain.repositories.StoreSupplierRepository;

@Repository
class JpaStoreSupplierRepository implements StoreSupplierRepository {

  private final SpringDataStoreSupplierRepository repository;

  JpaStoreSupplierRepository(SpringDataStoreSupplierRepository repository) {
    this.repository = repository;
  }

  @Override
  public Optional<StoreSupplier> findById(StoreSupplierId id) {
    return repository.findById(id);
  }

  @Override
  public StoreSupplier save(StoreSupplier storeSupplier) {
    return repository.save(storeSupplier);
  }
}
