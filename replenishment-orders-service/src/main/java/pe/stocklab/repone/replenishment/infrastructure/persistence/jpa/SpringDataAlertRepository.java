package pe.stocklab.repone.replenishment.infrastructure.persistence.jpa;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import pe.stocklab.repone.replenishment.domain.model.aggregates.Alert;
import pe.stocklab.repone.replenishment.domain.model.valueobjects.AlertType;

interface SpringDataAlertRepository extends JpaRepository<Alert, UUID> {

  boolean existsByStoreIdAndProductIdAndTypeAndEpisodeKey(
      UUID storeId, UUID productId, AlertType type, String episodeKey);

  Optional<Alert> findByIdAndStoreId(UUID id, UUID storeId);

  List<Alert> findAllByStoreIdOrderByCreatedAtDesc(UUID storeId);

  List<Alert> findAllByStoreIdAndReadAtIsNullOrderByCreatedAtDesc(UUID storeId);
}
