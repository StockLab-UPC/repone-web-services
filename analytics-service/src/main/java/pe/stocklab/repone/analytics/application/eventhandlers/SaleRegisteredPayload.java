package pe.stocklab.repone.analytics.application.eventhandlers;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

/** Fields of SaleRegistered (exchange repone.inventory) that this service uses. */
public record SaleRegisteredPayload(UUID storeId, Instant soldAt, List<Line> lines) {

  public record Line(UUID productId, int quantity, BigDecimal unitPrice) {}
}
