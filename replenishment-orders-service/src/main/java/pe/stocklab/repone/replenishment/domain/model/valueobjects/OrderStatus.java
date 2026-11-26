package pe.stocklab.repone.replenishment.domain.model.valueobjects;

/** Life cycle of a purchase order (figure 5 of the report). */
public enum OrderStatus {
  DRAFT,
  SENT,
  ACCEPTED,
  PARTIALLY_RECEIVED,
  RECEIVED,
  CANCELLED
}
