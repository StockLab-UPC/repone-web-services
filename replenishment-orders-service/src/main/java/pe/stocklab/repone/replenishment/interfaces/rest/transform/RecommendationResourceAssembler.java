package pe.stocklab.repone.replenishment.interfaces.rest.transform;

import pe.stocklab.repone.replenishment.domain.model.views.RecommendationView;
import pe.stocklab.repone.replenishment.interfaces.rest.resources.RecommendationResource;

public final class RecommendationResourceAssembler {

  private RecommendationResourceAssembler() {}

  public static RecommendationResource toResource(RecommendationView view) {
    return new RecommendationResource(
        view.productId(),
        view.productName(),
        view.sku(),
        view.supplierId(),
        view.supplierName(),
        view.status().name(),
        view.weeklyRate(),
        view.historyWeeks(),
        view.weeksMissing(),
        view.stock(),
        view.reorderPoint(),
        view.pendingQuantity(),
        view.suggestedQuantity(),
        view.approvedQuantity(),
        view.adjusted(),
        view.explanation());
  }
}
