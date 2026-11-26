package pe.stocklab.repone.replenishment.domain.repositories;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import pe.stocklab.repone.replenishment.domain.model.projections.ProductMetrics;

public interface ProductMetricsRepository {

  Optional<ProductMetrics> findById(UUID productId);

  List<ProductMetrics> findAllByStoreId(UUID storeId);

  List<ProductMetrics> findAllByStoreIdAndIdIn(UUID storeId, Collection<UUID> productIds);

  ProductMetrics save(ProductMetrics product);
}
