package pe.stocklab.repone.replenishment.infrastructure.persistence.jpa;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Repository;
import pe.stocklab.repone.replenishment.domain.model.projections.ProductMetrics;
import pe.stocklab.repone.replenishment.domain.repositories.ProductMetricsRepository;

@Repository
class JpaProductMetricsRepository implements ProductMetricsRepository {

  private final SpringDataProductMetricsRepository repository;

  JpaProductMetricsRepository(SpringDataProductMetricsRepository repository) {
    this.repository = repository;
  }

  @Override
  public Optional<ProductMetrics> findById(UUID productId) {
    return repository.findById(productId);
  }

  @Override
  public List<ProductMetrics> findAllByStoreId(UUID storeId) {
    return repository.findAllByStoreId(storeId);
  }

  @Override
  public List<ProductMetrics> findAllByStoreIdAndIdIn(UUID storeId, Collection<UUID> productIds) {
    return repository.findAllByStoreIdAndProductIdIn(storeId, productIds);
  }

  @Override
  public ProductMetrics save(ProductMetrics product) {
    return repository.save(product);
  }
}
