package pe.stocklab.repone.inventory.infrastructure.persistence.jpa;

import java.math.RoundingMode;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Repository;
import pe.stocklab.repone.inventory.domain.model.aggregates.Sale;
import pe.stocklab.repone.inventory.domain.model.views.DailySalesSummary;
import pe.stocklab.repone.inventory.domain.repositories.SaleRepository;

@Repository
class JpaSaleRepository implements SaleRepository {

  private final SpringDataSaleRepository repository;

  JpaSaleRepository(SpringDataSaleRepository repository) {
    this.repository = repository;
  }

  @Override
  public Sale save(Sale sale) {
    // Flush now so a duplicated (store_id, client_sale_id) fails inside the transaction.
    return repository.saveAndFlush(sale);
  }

  @Override
  public Optional<Sale> findByStoreIdAndClientSaleId(UUID storeId, UUID clientSaleId) {
    return repository.findByStoreIdAndClientSaleId(storeId, clientSaleId);
  }

  @Override
  public DailySalesSummary summarize(UUID storeId, Instant from, Instant to) {
    var row = repository.summarize(storeId, from, to);
    return new DailySalesSummary(
        row.getSalesCount(), row.getUnitsSold(), row.getTotal().setScale(2, RoundingMode.HALF_UP));
  }
}
