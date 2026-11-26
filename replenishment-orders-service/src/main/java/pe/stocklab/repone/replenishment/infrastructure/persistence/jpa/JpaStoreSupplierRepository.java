package pe.stocklab.repone.replenishment.infrastructure.persistence.jpa;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Repository;
import pe.stocklab.repone.replenishment.domain.model.projections.StoreSupplier;
import pe.stocklab.repone.replenishment.domain.model.projections.StoreSupplierId;
import pe.stocklab.repone.replenishment.domain.repositories.StoreSupplierRepository;

@Repository
class JpaStoreSupplierRepository implements StoreSupplierRepository {

  private final SpringDataStoreSupplierRepository repository;

  JpaStoreSupplierRepository(SpringDataStoreSupplierRepository repository) {
    this.repository = repository;
  }

  @Override
  public Optional<StoreSupplier> find(UUID storeId, UUID supplierId) {
    return repository.findById(new StoreSupplierId(storeId, supplierId));
  }

  @Override
  public List<StoreSupplier> findAllByStoreId(UUID storeId) {
    return repository.findAllByIdStoreId(storeId);
  }

  @Override
  public StoreSupplier save(StoreSupplier supplier) {
    return repository.save(supplier);
  }
}
