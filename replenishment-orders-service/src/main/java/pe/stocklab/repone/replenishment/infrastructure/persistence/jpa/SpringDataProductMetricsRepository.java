package pe.stocklab.repone.replenishment.infrastructure.persistence.jpa;

import java.util.Collection;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import pe.stocklab.repone.replenishment.domain.model.projections.ProductMetrics;

interface SpringDataProductMetricsRepository extends JpaRepository<ProductMetrics, UUID> {

  List<ProductMetrics> findAllByStoreId(UUID storeId);

  List<ProductMetrics> findAllByStoreIdAndProductIdIn(UUID storeId, Collection<UUID> productIds);
}
