package pe.stocklab.repone.inventory.infrastructure.persistence.jpa;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Repository;
import pe.stocklab.repone.inventory.domain.model.entities.Lot;
import pe.stocklab.repone.inventory.domain.model.views.LotView;
import pe.stocklab.repone.inventory.domain.repositories.LotRepository;

@Repository
class JpaLotRepository implements LotRepository {

  private final SpringDataLotRepository repository;

  JpaLotRepository(SpringDataLotRepository repository) {
    this.repository = repository;
  }

  @Override
  public Lot save(Lot lot) {
    return repository.save(lot);
  }

  @Override
  public List<Lot> findAvailableByProductIds(Collection<UUID> productIds) {
    return repository.findAvailable(productIds);
  }

  @Override
  public int sumRemainingByProductId(UUID productId) {
    return repository.sumRemaining(productId);
  }

  @Override
  public List<LotView> findExpiring(UUID storeId, LocalDate until) {
    return repository.findExpiring(storeId, until);
  }
}
