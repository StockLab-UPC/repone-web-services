package pe.stocklab.repone.inventory.domain.model.events;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import pe.stocklab.repone.inventory.domain.model.aggregates.Sale;

/** Published so Replenishment and Analytics update rotation without calling this service. */
public record SaleRegistered(
    UUID saleId,
    UUID storeId,
    UUID clientSaleId,
    Instant soldAt,
    BigDecimal total,
    List<Line> lines) {

  public static final String TYPE = "SaleRegistered";

  public record Line(UUID productId, int quantity, BigDecimal unitPrice) {}

  public static SaleRegistered from(Sale sale) {
    return new SaleRegistered(
        sale.getId(),
        sale.getStoreId(),
        sale.getClientSaleId(),
        sale.getSoldAt(),
        sale.total(),
        sale.getLines().stream()
            .map(line -> new Line(line.productId(), line.quantity(), line.unitPrice()))
            .toList());
  }
}
