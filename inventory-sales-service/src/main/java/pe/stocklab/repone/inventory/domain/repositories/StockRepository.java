package pe.stocklab.repone.inventory.domain.repositories;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import pe.stocklab.repone.inventory.domain.model.entities.Stock;

public interface StockRepository {

  Stock save(Stock stock);

  Optional<Stock> findByProductId(UUID productId);

  /** Locks the stock rows for update, always in ascending product id order to avoid deadlocks. */
  List<Stock> lockAllByProductIds(Collection<UUID> productIds);
}
