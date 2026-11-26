package pe.stocklab.repone.inventory.infrastructure.persistence.jpa;

import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;
import pe.stocklab.repone.inventory.domain.model.aggregates.Product;
import pe.stocklab.repone.inventory.domain.model.views.ProductStockView;
import pe.stocklab.repone.inventory.domain.repositories.ProductRepository;

@Repository
class JpaProductRepository implements ProductRepository {

  private final SpringDataProductRepository repository;

  JpaProductRepository(SpringDataProductRepository repository) {
    this.repository = repository;
  }

  @Override
  public Product save(Product product) {
    return repository.saveAndFlush(product);
  }

  @Override
  public boolean existsByStoreIdAndSku(UUID storeId, String sku) {
    return repository.existsByStoreIdAndSku(storeId, sku);
  }

  @Override
  public List<Product> findAllByStoreIdAndIdIn(UUID storeId, Collection<UUID> productIds) {
    return repository.findAllByStoreIdAndIdIn(storeId, productIds);
  }

  @Override
  public Optional<Product> findByStoreIdAndId(UUID storeId, UUID productId) {
    return repository.findByStoreIdAndId(storeId, productId);
  }

  @Override
  public Optional<ProductStockView> findViewByStoreIdAndId(UUID storeId, UUID productId) {
    return repository.findViewByStoreIdAndId(storeId, productId);
  }

  @Override
  public Page<ProductStockView> findWithStock(UUID storeId, String query, Pageable pageable) {
    if (query == null) {
      return repository.findAllWithStock(storeId, pageable);
    }
    String lower = query.toLowerCase(Locale.ROOT);
    String pattern = "%" + lower.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_") + "%";
    return repository.searchWithStock(storeId, query, lower, pattern, pageable);
  }
}
