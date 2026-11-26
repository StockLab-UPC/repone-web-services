package pe.stocklab.repone.replenishment.domain.model.valueobjects;

public enum AlertType {
  /** US10: the product reached its reorder point. */
  LOW_STOCK,
  /** US11: a lot expires in less than 30 days. */
  EXPIRING
}
