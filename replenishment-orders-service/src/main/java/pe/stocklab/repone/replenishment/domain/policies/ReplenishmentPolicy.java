package pe.stocklab.repone.replenishment.domain.policies;

import pe.stocklab.repone.replenishment.domain.model.valueobjects.ReplenishmentInput;
import pe.stocklab.repone.replenishment.domain.model.valueobjects.Suggestion;

/**
 * Strategy that turns the sales history and stock of a product into a suggested quantity
 * (Iteration 3, QA07). Implementations are pure functions, so the rule can change without
 * touching the API, the controllers or Inventory & Sales.
 */
public interface ReplenishmentPolicy {

  String name();

  Suggestion suggest(ReplenishmentInput input);
}
