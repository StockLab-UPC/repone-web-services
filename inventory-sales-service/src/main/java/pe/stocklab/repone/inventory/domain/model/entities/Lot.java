package pe.stocklab.repone.inventory.domain.model.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;
import pe.stocklab.repone.shared.domain.DomainRuleViolationException;

/**
 * Units of a product that expire on the same date (US11). Sales take units from the lot that
 * expires first (FEFO), so the remaining quantity shows what is really about to expire.
 */
@Entity
@Table(name = "lots")
public class Lot {

  @Id private UUID id;

  @Column(name = "product_id", nullable = false)
  private UUID productId;

  @Column(name = "expires_on", nullable = false)
  private LocalDate expiresOn;

  @Column(name = "remaining_quantity", nullable = false)
  private int remainingQuantity;

  @Column(name = "created_at", nullable = false)
  private Instant createdAt;

  protected Lot() {}

  public Lot(UUID productId, LocalDate expiresOn, int quantity) {
    if (expiresOn == null) {
      throw new DomainRuleViolationException("La fecha de vencimiento es obligatoria");
    }
    if (quantity <= 0) {
      throw new DomainRuleViolationException("El lote debe tener al menos una unidad");
    }
    this.id = UUID.randomUUID();
    this.productId = productId;
    this.expiresOn = expiresOn;
    this.remainingQuantity = quantity;
    this.createdAt = Instant.now();
  }

  /** Takes up to {@code units} from the lot and returns how many it could take. */
  public int consume(int units) {
    int taken = Math.min(units, remainingQuantity);
    remainingQuantity -= taken;
    return taken;
  }

  public UUID getId() {
    return id;
  }

  public UUID getProductId() {
    return productId;
  }

  public LocalDate getExpiresOn() {
    return expiresOn;
  }

  public int getRemainingQuantity() {
    return remainingQuantity;
  }
}
