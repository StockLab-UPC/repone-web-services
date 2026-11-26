package pe.stocklab.repone.replenishment.infrastructure.persistence.jpa;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Repository;
import pe.stocklab.repone.replenishment.domain.model.aggregates.Alert;
import pe.stocklab.repone.replenishment.domain.model.valueobjects.AlertType;
import pe.stocklab.repone.replenishment.domain.repositories.AlertRepository;

@Repository
class JpaAlertRepository implements AlertRepository {

  private final SpringDataAlertRepository repository;

  JpaAlertRepository(SpringDataAlertRepository repository) {
    this.repository = repository;
  }

  @Override
  public Alert save(Alert alert) {
    return repository.save(alert);
  }

  @Override
  public boolean exists(UUID storeId, UUID productId, AlertType type, String episodeKey) {
    return repository.existsByStoreIdAndProductIdAndTypeAndEpisodeKey(
        storeId, productId, type, episodeKey);
  }

  @Override
  public Optional<Alert> findByIdAndStoreId(UUID alertId, UUID storeId) {
    return repository.findByIdAndStoreId(alertId, storeId);
  }

  @Override
  public List<Alert> findAllByStoreId(UUID storeId, boolean unreadOnly) {
    return unreadOnly
        ? repository.findAllByStoreIdAndReadAtIsNullOrderByCreatedAtDesc(storeId)
        : repository.findAllByStoreIdOrderByCreatedAtDesc(storeId);
  }
}
