package pe.stocklab.repone.supplier.infrastructure.persistence.jpa;

import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Repository;
import pe.stocklab.repone.supplier.domain.model.aggregates.Supplier;
import pe.stocklab.repone.supplier.domain.repositories.SupplierRepository;

@Repository
class JpaSupplierRepository implements SupplierRepository {

  private final SpringDataSupplierRepository repository;

  JpaSupplierRepository(SpringDataSupplierRepository repository) {
    this.repository = repository;
  }

  @Override
  public Supplier save(Supplier supplier) {
    return repository.saveAndFlush(supplier);
  }

  @Override
  public Optional<Supplier> findById(UUID supplierId) {
    return repository.findById(supplierId);
  }

  @Override
  public List<Supplier> findRegisteredNotLinkedTo(UUID storeId) {
    return repository.findRegisteredNotLinkedTo(storeId);
  }

  @Override
  public boolean existsLinkedWithName(UUID storeId, String name) {
    return repository.existsLinkedWithName(storeId, name.trim().toLowerCase(Locale.ROOT));
  }
}
