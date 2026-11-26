package pe.stocklab.repone.inventory.domain.repositories;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.UUID;
import pe.stocklab.repone.inventory.domain.model.entities.Lot;
import pe.stocklab.repone.inventory.domain.model.views.LotView;

public interface LotRepository {

  Lot save(Lot lot);

  /** Lots with units left, ordered by product and expiration date (first to expire first). */
  List<Lot> findAvailableByProductIds(Collection<UUID> productIds);

  int sumRemainingByProductId(UUID productId);

  /** Lots of the store with units left that expire on or before {@code until}. */
  List<LotView> findExpiring(UUID storeId, LocalDate until);
}
