package pe.stocklab.repone.replenishment.domain.model.projections;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

/** Lot with an expiration date, copied from LotRegistered and LotChanged (US11). */
@Entity
@Table(name = "lots")
public class TrackedLot {

  @Id
  @Column(name = "lot_id")
  private UUID lotId;

  @Column(name = "store_id", nullable = false)
  private UUID storeId;

  @Column(name = "product_id", nullable = false)
  private UUID productId;

  @Column(name = "expires_on", nullable = false)
  private LocalDate expiresOn;

  @Column(name = "remaining_quantity", nullable = false)
  private int remainingQuantity;

  @Column(name = "updated_at", nullable = false)
  private Instant updatedAt;

  protected TrackedLot() {}

  public TrackedLot(UUID lotId, UUID storeId, UUID productId) {
    this.lotId = lotId;
    this.storeId = storeId;
    this.productId = productId;
  }

  public void update(LocalDate expiresOn, int remainingQuantity) {
    this.expiresOn = expiresOn;
    this.remainingQuantity = Math.max(0, remainingQuantity);
    this.updatedAt = Instant.now();
  }

  public boolean expiresWithin(LocalDate today, int days) {
    return remainingQuantity > 0 && !expiresOn.isAfter(today.plusDays(days));
  }

  public UUID getLotId() {
    return lotId;
  }

  public UUID getStoreId() {
    return storeId;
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
