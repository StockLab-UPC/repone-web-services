package pe.stocklab.repone.replenishment.domain.model.valueobjects;

public enum RecommendationStatus {
  /** The product has enough sales history to suggest a quantity. */
  READY,
  /** US07: fewer than four complete weeks of sales, the suggestion is not shown yet. */
  LEARNING
}
