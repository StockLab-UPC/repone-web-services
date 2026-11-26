package pe.stocklab.repone.supplier.application.eventhandlers;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

/** Fields of OrderSent (exchange repone.replenishment) that this service uses. */
public record OrderSentPayload(
    UUID storeId,
    UUID orderId,
    UUID supplierId,
    Instant issuedAt,
    BigDecimal total,
    List<Line> lines) {

  public record Line(
      int lineNo,
      UUID productId,
      String productName,
      String sku,
      int quantity,
      BigDecimal priceSnapshot) {}
}
