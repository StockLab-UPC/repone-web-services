package pe.stocklab.repone.replenishment.domain.repositories;

import java.util.Collection;
import java.util.List;
import java.util.UUID;
import pe.stocklab.repone.replenishment.domain.model.entities.RecommendationSnapshot;
import pe.stocklab.repone.replenishment.domain.model.entities.SuggestionAdjustment;

public interface SuggestionAdjustmentRepository {

  RecommendationSnapshot save(RecommendationSnapshot recommendation);

  SuggestionAdjustment save(SuggestionAdjustment adjustment);

  /** Adjustments of the store that were not cleared yet. */
  List<SuggestionAdjustment> findActiveByStoreId(UUID storeId);

  List<SuggestionAdjustment> findActive(UUID storeId, Collection<UUID> productIds);
}
