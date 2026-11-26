package pe.stocklab.repone.replenishment.infrastructure.persistence.jpa;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Repository;
import pe.stocklab.repone.replenishment.domain.model.projections.TrackedLot;
import pe.stocklab.repone.replenishment.domain.repositories.TrackedLotRepository;

@Repository
class JpaTrackedLotRepository implements TrackedLotRepository {

  private final SpringDataTrackedLotRepository repository;

  JpaTrackedLotRepository(SpringDataTrackedLotRepository repository) {
    this.repository = repository;
  }

  @Override
  public Optional<TrackedLot> findById(UUID lotId) {
    return repository.findById(lotId);
  }

  @Override
  public TrackedLot save(TrackedLot lot) {
    return repository.save(lot);
  }

  @Override
  public List<TrackedLot> findAllWithUnitsExpiringUntil(LocalDate date) {
    return repository.findAllByRemainingQuantityGreaterThanAndExpiresOnLessThanEqual(0, date);
  }
}
