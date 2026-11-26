package pe.stocklab.repone.inventory.infrastructure.persistence.jpa;

import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Repository;
import pe.stocklab.repone.inventory.domain.model.entities.ProductSupplier;
import pe.stocklab.repone.inventory.domain.repositories.ProductSupplierRepository;

@Repository
class JpaProductSupplierRepository implements ProductSupplierRepository {

  private final SpringDataProductSupplierRepository repository;

  JpaProductSupplierRepository(SpringDataProductSupplierRepository repository) {
    this.repository = repository;
  }

  @Override
  public Optional<ProductSupplier> findByProductId(UUID productId) {
    return repository.findById(productId);
  }

  @Override
  public ProductSupplier save(ProductSupplier productSupplier) {
    return repository.save(productSupplier);
  }
}
