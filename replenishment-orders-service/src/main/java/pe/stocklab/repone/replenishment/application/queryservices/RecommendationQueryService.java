package pe.stocklab.repone.replenishment.application.queryservices;

import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.stocklab.repone.replenishment.domain.model.valueobjects.RecommendationStatus;
import pe.stocklab.repone.replenishment.domain.model.views.RecommendationView;

/** US07 and US08: list of products to replenish, the largest suggestions first. */
@Service
public class RecommendationQueryService {

  private static final Comparator<RecommendationView> ORDER =
      Comparator.comparing((RecommendationView view) -> view.status() != RecommendationStatus.READY)
          .thenComparing(RecommendationView::approvedQuantity, Comparator.reverseOrder())
          .thenComparing(
              view -> view.productName() == null ? "" : view.productName(),
              String.CASE_INSENSITIVE_ORDER);

  private final RecommendationCalculator calculator;

  public RecommendationQueryService(RecommendationCalculator calculator) {
    this.calculator = calculator;
  }

  /**
   * @param all false keeps only what needs attention: a suggestion above zero, products still
   *     learning, products at or below their reorder point and adjusted ones
   */
  @Transactional(readOnly = true)
  public List<RecommendationView> list(UUID storeId, boolean all) {
    return calculator.forStore(storeId).stream()
        .filter(view -> all || needsAttention(view))
        .sorted(ORDER)
        .toList();
  }

  private static boolean needsAttention(RecommendationView view) {
    return view.suggestedQuantity() > 0
        || view.adjusted()
        || view.status() == RecommendationStatus.LEARNING
        || view.stock() <= view.reorderPoint();
  }
}
