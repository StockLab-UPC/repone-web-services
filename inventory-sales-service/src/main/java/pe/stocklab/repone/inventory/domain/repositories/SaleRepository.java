package pe.stocklab.repone.inventory.domain.repositories;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import pe.stocklab.repone.inventory.domain.model.aggregates.Sale;
import pe.stocklab.repone.inventory.domain.model.views.DailySalesSummary;

public interface SaleRepository {

  Sale save(Sale sale);

  Optional<Sale> findByStoreIdAndClientSaleId(UUID storeId, UUID clientSaleId);

  /** Sales of the store sold in [from, to). */
  DailySalesSummary summarize(UUID storeId, Instant from, Instant to);
}
