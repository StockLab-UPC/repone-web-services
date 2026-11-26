package pe.stocklab.repone.inventory.domain.model.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.time.Instant;
import java.util.UUID;
import pe.stocklab.repone.inventory.domain.exceptions.InsufficientStockException;
import pe.stocklab.repone.shared.domain.DomainRuleViolationException;

/** Units available of a product. The quantity never becomes negative. */
@Entity
@Table(name = "stocks")
public class Stock {

  @Id
  @Column(name = "product_id")
  private UUID productId;

  @Column(nullable = false)
  private int quantity;

  @Column(name = "reorder_point", nullable = false)
  private int reorderPoint;

  @Version private Long version;

  @Column(name = "updated_at", nullable = false)
  private Instant updatedAt;

  protected Stock() {}

  public Stock(UUID productId, int initialQuantity, int reorderPoint) {
    if (initialQuantity < 0) {
      throw new DomainRuleViolationException("El stock inicial no puede ser negativo");
    }
    if (reorderPoint < 0) {
      throw new DomainRuleViolationException("El punto de reorden no puede ser negativo");
    }
    this.productId = productId;
    this.quantity = initialQuantity;
    this.reorderPoint = reorderPoint;
    this.updatedAt = Instant.now();
  }

  /** Takes units out of the stock or fails without changing it. */
  public void decrease(int units) {
    if (units <= 0) {
      throw new DomainRuleViolationException("La cantidad vendida debe ser mayor que cero");
    }
    if (units > quantity) {
      throw new InsufficientStockException(productId, quantity, units);
    }
    quantity -= units;
    updatedAt = Instant.now();
  }

  /** US16: adds the units received from a supplier. */
  public void increase(int units) {
    if (units <= 0) {
      throw new DomainRuleViolationException("La cantidad recibida debe ser mayor que cero");
    }
    quantity += units;
    updatedAt = Instant.now();
  }

  /** US03 and US10: the product is low when its quantity reaches the reorder point. */
  public boolean isLow() {
    return quantity <= reorderPoint;
  }

  public UUID getProductId() {
    return productId;
  }

  public int getQuantity() {
    return quantity;
  }

  public int getReorderPoint() {
    return reorderPoint;
  }
}
