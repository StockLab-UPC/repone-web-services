package pe.stocklab.repone.inventory.domain.model.factories;

import java.math.RoundingMode;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import pe.stocklab.repone.inventory.domain.model.aggregates.Sale;
import pe.stocklab.repone.inventory.domain.model.valueobjects.SaleLine;
import pe.stocklab.repone.shared.domain.DomainRuleViolationException;

/** Single place that validates the data of a new sale before creating the aggregate. */
public final class SaleFactory {

  static final int MAX_LINES = 200;
  private static final Duration MAX_CLOCK_SKEW = Duration.ofMinutes(5);

  private SaleFactory() {}

  public static Sale create(
      UUID storeId, UUID clientSaleId, UUID deviceId, Instant soldAt, List<SaleLine> lines) {
    if (clientSaleId == null) {
      throw new DomainRuleViolationException("La venta necesita un identificador (clientSaleId)");
    }
    if (soldAt == null || soldAt.isAfter(Instant.now().plus(MAX_CLOCK_SKEW))) {
      throw new DomainRuleViolationException("La fecha de la venta no es válida");
    }
    if (lines == null || lines.isEmpty()) {
      throw new DomainRuleViolationException("La venta debe tener al menos un producto");
    }
    if (lines.size() > MAX_LINES) {
      throw new DomainRuleViolationException("La venta no puede tener más de " + MAX_LINES + " líneas");
    }
    List<SaleLine> normalized =
        lines.stream()
            .map(
                line -> {
                  if (line.productId() == null) {
                    throw new DomainRuleViolationException("Cada línea debe indicar el producto");
                  }
                  if (line.quantity() <= 0) {
                    throw new DomainRuleViolationException("La cantidad debe ser mayor que cero");
                  }
                  if (line.unitPrice() == null || line.unitPrice().signum() < 0) {
                    throw new DomainRuleViolationException("El precio no puede ser negativo");
                  }
                  return new SaleLine(
                      line.productId(),
                      line.quantity(),
                      line.unitPrice().setScale(2, RoundingMode.HALF_UP));
                })
            .toList();
    return new Sale(storeId, clientSaleId, deviceId, soldAt, normalized);
  }
}
