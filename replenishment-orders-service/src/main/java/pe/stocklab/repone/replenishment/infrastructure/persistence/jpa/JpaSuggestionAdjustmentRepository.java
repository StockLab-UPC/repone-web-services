package pe.stocklab.repone.replenishment.infrastructure.persistence.jpa;

import java.util.Collection;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Repository;
import pe.stocklab.repone.replenishment.domain.model.entities.RecommendationSnapshot;
import pe.stocklab.repone.replenishment.domain.model.entities.SuggestionAdjustment;
import pe.stocklab.repone.replenishment.domain.repositories.SuggestionAdjustmentRepository;

@Repository
class JpaSuggestionAdjustmentRepository implements SuggestionAdjustmentRepository {

  private final SpringDataRecommendationSnapshotRepository recommendations;
  private final SpringDataSuggestionAdjustmentRepository adjustments;

  JpaSuggestionAdjustmentRepository(
      SpringDataRecommendationSnapshotRepository recommendations,
      SpringDataSuggestionAdjustmentRepository adjustments) {
    this.recommendations = recommendations;
    this.adjustments = adjustments;
  }

  @Override
  public RecommendationSnapshot save(RecommendationSnapshot recommendation) {
    return recommendations.save(recommendation);
  }

  @Override
  public SuggestionAdjustment save(SuggestionAdjustment adjustment) {
    return adjustments.save(adjustment);
  }

  @Override
  public List<SuggestionAdjustment> findActiveByStoreId(UUID storeId) {
    return adjustments.findAllByStoreIdAndClearedAtIsNullOrderByCreatedAt(storeId);
  }

  @Override
  public List<SuggestionAdjustment> findActive(UUID storeId, Collection<UUID> productIds) {
    return adjustments.findAllByStoreIdAndProductIdInAndClearedAtIsNull(storeId, productIds);
  }
}
