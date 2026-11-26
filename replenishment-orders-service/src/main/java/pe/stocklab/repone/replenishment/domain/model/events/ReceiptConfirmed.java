package pe.stocklab.repone.replenishment.domain.model.events;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import pe.stocklab.repone.replenishment.domain.model.aggregates.Order;
import pe.stocklab.repone.replenishment.domain.model.entities.Receipt;

/**
 * Published when goods arrive (US16). Inventory & Sales adds the units to the stock exactly once
 * per receiptId.
 */
public record ReceiptConfirmed(
    UUID storeId, UUID orderId, UUID receiptId, Instant receivedAt, List<Line> lines) {

  public static final String TYPE = "ReceiptConfirmed";

  public record Line(UUID productId, int quantity) {}

  public static ReceiptConfirmed from(Order order, Receipt receipt) {
    return new ReceiptConfirmed(
        order.getStoreId(),
        order.getId(),
        receipt.getId(),
        receipt.getReceivedAt(),
        receipt.getLines().stream()
            .map(line -> new Line(line.productId(), line.quantity()))
            .toList());
  }
}
