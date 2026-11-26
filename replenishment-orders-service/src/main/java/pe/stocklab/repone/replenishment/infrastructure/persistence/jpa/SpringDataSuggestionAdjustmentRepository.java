package pe.stocklab.repone.replenishment.infrastructure.persistence.jpa;

import java.util.Collection;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import pe.stocklab.repone.replenishment.domain.model.entities.SuggestionAdjustment;

interface SpringDataSuggestionAdjustmentRepository
    extends JpaRepository<SuggestionAdjustment, UUID> {

  List<SuggestionAdjustment> findAllByStoreIdAndClearedAtIsNullOrderByCreatedAt(UUID storeId);

  List<SuggestionAdjustment> findAllByStoreIdAndProductIdInAndClearedAtIsNull(
      UUID storeId, Collection<UUID> productIds);
}
