package pe.stocklab.repone.inventory.infrastructure.persistence.jpa;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Repository;
import pe.stocklab.repone.inventory.domain.model.entities.Stock;
import pe.stocklab.repone.inventory.domain.repositories.StockRepository;

@Repository
class JpaStockRepository implements StockRepository {

  private final SpringDataStockRepository repository;

  JpaStockRepository(SpringDataStockRepository repository) {
    this.repository = repository;
  }

  @Override
  public Stock save(Stock stock) {
    return repository.save(stock);
  }

  @Override
  public Optional<Stock> findByProductId(UUID productId) {
    return repository.findById(productId);
  }

  @Override
  public List<Stock> lockAllByProductIds(Collection<UUID> productIds) {
    return repository.lockAllByProductIds(productIds);
  }
}
