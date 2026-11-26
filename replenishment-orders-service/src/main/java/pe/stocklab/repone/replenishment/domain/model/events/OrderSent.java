package pe.stocklab.repone.replenishment.domain.model.events;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import pe.stocklab.repone.replenishment.domain.model.aggregates.Order;

/** Published when an order goes to a supplier registered on the platform (US14, US18). */
public record OrderSent(
    UUID storeId,
    UUID orderId,
    UUID supplierId,
    Instant issuedAt,
    BigDecimal total,
    List<Line> lines) {

  public static final String TYPE = "OrderSent";

  public record Line(
      int lineNo,
      UUID productId,
      String productName,
      String sku,
      int quantity,
      BigDecimal priceSnapshot) {}

  public static OrderSent from(Order order) {
    return new OrderSent(
        order.getStoreId(),
        order.getId(),
        order.getSupplierId(),
        order.getIssuedAt(),
        order.total(),
        order.getLines().stream()
            .map(
                line ->
                    new Line(
                        line.getLineNo(),
                        line.getProductId(),
                        line.getProductName(),
                        line.getSku(),
                        line.getQuantity(),
                        line.getPriceSnapshot()))
            .toList());
  }
}
