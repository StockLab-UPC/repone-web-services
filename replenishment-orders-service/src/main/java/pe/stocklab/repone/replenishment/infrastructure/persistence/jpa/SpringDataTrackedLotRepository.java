package pe.stocklab.repone.replenishment.infrastructure.persistence.jpa;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import pe.stocklab.repone.replenishment.domain.model.projections.TrackedLot;

interface SpringDataTrackedLotRepository extends JpaRepository<TrackedLot, UUID> {

  List<TrackedLot> findAllByRemainingQuantityGreaterThanAndExpiresOnLessThanEqual(
      int remainingQuantity, LocalDate expiresOn);
}
