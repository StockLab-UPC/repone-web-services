package pe.stocklab.repone.inventory.application.commandservices;

import java.util.List;
import java.util.UUID;

/** Goods received for a purchase order, as confirmed by the store in Replenishment (US16). */
public record ApplyReceiptCommand(UUID storeId, UUID orderId, UUID receiptId, List<Line> lines) {

  public record Line(UUID productId, int quantity) {}
}
