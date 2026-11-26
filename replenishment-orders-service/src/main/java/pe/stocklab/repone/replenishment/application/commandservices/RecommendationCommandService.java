package pe.stocklab.repone.replenishment.application.commandservices;

import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.stocklab.repone.replenishment.application.queryservices.RecommendationCalculator;
import pe.stocklab.repone.replenishment.domain.model.entities.RecommendationSnapshot;
import pe.stocklab.repone.replenishment.domain.model.entities.SuggestionAdjustment;
import pe.stocklab.repone.replenishment.domain.model.views.RecommendationView;
import pe.stocklab.repone.replenishment.domain.repositories.SuggestionAdjustmentRepository;
import pe.stocklab.repone.replenishment.domain.services.BusinessCalendar;
import pe.stocklab.repone.shared.error.ResourceNotFoundException;

/** US09: the owner changes the suggested quantity, or goes back to it. */
@Service
public class RecommendationCommandService {

  private final RecommendationCalculator calculator;
  private final SuggestionAdjustmentRepository adjustmentRepository;
  private final BusinessCalendar calendar;

  public RecommendationCommandService(
      RecommendationCalculator calculator,
      SuggestionAdjustmentRepository adjustmentRepository,
      BusinessCalendar calendar) {
    this.calculator = calculator;
    this.adjustmentRepository = adjustmentRepository;
    this.calendar = calendar;
  }

  /** Keeps the suggestion as it was and the quantity approved by the owner. */
  @Transactional
  public RecommendationView adjust(
      UUID storeId, UUID productId, int approvedQuantity, UUID actorUserId) {
    RecommendationView current = find(storeId, productId);
    clearActive(storeId, productId);
    RecommendationSnapshot snapshot =
        adjustmentRepository.save(
            new RecommendationSnapshot(
                storeId,
                productId,
                current.weeklyRate(),
                current.suggestedQuantity(),
                calendar.now()));
    adjustmentRepository.save(
        new SuggestionAdjustment(
            snapshot, storeId, productId, approvedQuantity, actorUserId, calendar.now()));
    return find(storeId, productId);
  }

  @Transactional
  public void revert(UUID storeId, UUID productId) {
    find(storeId, productId);
    clearActive(storeId, productId);
  }

  private void clearActive(UUID storeId, UUID productId) {
    adjustmentRepository
        .findActive(storeId, List.of(productId))
        .forEach(adjustment -> adjustment.clear(calendar.now()));
  }

  private RecommendationView find(UUID storeId, UUID productId) {
    return calculator
        .forProduct(storeId, productId)
        .orElseThrow(
            () ->
                new ResourceNotFoundException(
                    "PRODUCT_NOT_FOUND", "El producto no existe en su local"));
  }
}
