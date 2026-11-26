package pe.stocklab.repone.inventory.infrastructure.persistence.jpa;

import java.util.List;
import org.springframework.stereotype.Repository;
import pe.stocklab.repone.inventory.domain.model.entities.StockMovement;
import pe.stocklab.repone.inventory.domain.repositories.StockMovementRepository;

@Repository
class JpaStockMovementRepository implements StockMovementRepository {

  private final SpringDataStockMovementRepository repository;

  JpaStockMovementRepository(SpringDataStockMovementRepository repository) {
    this.repository = repository;
  }

  @Override
  public void saveAll(List<StockMovement> movements) {
    repository.saveAll(movements);
  }
}
