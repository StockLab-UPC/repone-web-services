package pe.stocklab.repone.inventory.domain.model.valueobjects;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.UUID;

/** Product, units and unit price of one line of a sale. */
@Embeddable
public record SaleLine(
    @Column(name = "product_id", nullable = false) UUID productId,
    @Column(name = "quantity", nullable = false) int quantity,
    @Column(name = "unit_price", nullable = false, precision = 12, scale = 2) BigDecimal unitPrice) {

  public BigDecimal subtotal() {
    return unitPrice.multiply(BigDecimal.valueOf(quantity)).setScale(2, RoundingMode.HALF_UP);
  }
}
