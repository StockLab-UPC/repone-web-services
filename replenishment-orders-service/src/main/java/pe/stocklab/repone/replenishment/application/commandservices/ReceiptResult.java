package pe.stocklab.repone.replenishment.application.commandservices;

import pe.stocklab.repone.replenishment.domain.model.views.OrderDetails;

/** Order after a receipt; replayed is true when the receipt had already been applied. */
public record ReceiptResult(OrderDetails order, boolean replayed) {}
