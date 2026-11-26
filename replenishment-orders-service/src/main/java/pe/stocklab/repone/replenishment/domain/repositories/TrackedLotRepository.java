package pe.stocklab.repone.replenishment.domain.repositories;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import pe.stocklab.repone.replenishment.domain.model.projections.TrackedLot;

public interface TrackedLotRepository {

  Optional<TrackedLot> findById(UUID lotId);

  TrackedLot save(TrackedLot lot);

  /** Lots with units left that expire on or before the given date. */
  List<TrackedLot> findAllWithUnitsExpiringUntil(LocalDate date);
}
