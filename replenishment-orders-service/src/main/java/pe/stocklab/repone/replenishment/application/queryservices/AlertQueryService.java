package pe.stocklab.repone.replenishment.application.queryservices;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.stocklab.repone.replenishment.domain.model.projections.ProductMetrics;
import pe.stocklab.repone.replenishment.domain.model.views.AlertView;
import pe.stocklab.repone.replenishment.domain.repositories.AlertRepository;
import pe.stocklab.repone.replenishment.domain.repositories.ProductMetricsRepository;

/** US10 and US11: alerts of the store, newest first. */
@Service
public class AlertQueryService {

  private final AlertRepository alertRepository;
  private final ProductMetricsRepository productRepository;

  public AlertQueryService(
      AlertRepository alertRepository, ProductMetricsRepository productRepository) {
    this.alertRepository = alertRepository;
    this.productRepository = productRepository;
  }

  @Transactional(readOnly = true)
  public List<AlertView> list(UUID storeId, boolean unreadOnly) {
    Map<UUID, String> names =
        productRepository.findAllByStoreId(storeId).stream()
            .collect(
                Collectors.toMap(ProductMetrics::getProductId, ProductMetrics::displayName));
    return alertRepository.findAllByStoreId(storeId, unreadOnly).stream()
        .map(alert -> new AlertView(alert, names.get(alert.getProductId())))
        .toList();
  }
}
