package pe.stocklab.repone.replenishment.domain.repositories;

import java.time.LocalDate;
import java.util.Map;
import java.util.UUID;

/** Units sold per product and business day, the history behind the weekly rate (US07). */
public interface DailySalesRepository {

  void addUnits(UUID storeId, UUID productId, LocalDate businessDate, int units);

  /** Units sold of each product of the store between from (inclusive) and to (exclusive). */
  Map<UUID, Integer> unitsByProduct(UUID storeId, LocalDate from, LocalDate to);
}
