package pe.stocklab.repone.replenishment.domain.repositories;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import pe.stocklab.repone.replenishment.domain.model.aggregates.Alert;
import pe.stocklab.repone.replenishment.domain.model.valueobjects.AlertType;

public interface AlertRepository {

  Alert save(Alert alert);

  boolean exists(UUID storeId, UUID productId, AlertType type, String episodeKey);

  Optional<Alert> findByIdAndStoreId(UUID alertId, UUID storeId);

  /** Newest first. */
  List<Alert> findAllByStoreId(UUID storeId, boolean unreadOnly);
}
