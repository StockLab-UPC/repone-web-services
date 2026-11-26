package pe.stocklab.repone.inventory.domain.model.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;
import pe.stocklab.repone.inventory.domain.model.valueobjects.MovementReason;

/** Trace of every change of stock, so the quantity can always be explained. */
@Entity
@Table(name = "movements")
public class StockMovement {

  @Id private UUID id;

  @Column(name = "product_id", nullable = false)
  private UUID productId;

  @Column(nullable = false)
  private int delta;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 30)
  private MovementReason reason;

  @Column(name = "reference_id")
  private UUID referenceId;

  @Column(name = "created_at", nullable = false)
  private Instant createdAt;

  protected StockMovement() {}

  private StockMovement(UUID productId, int delta, MovementReason reason, UUID referenceId) {
    this.id = UUID.randomUUID();
    this.productId = productId;
    this.delta = delta;
    this.reason = reason;
    this.referenceId = referenceId;
    this.createdAt = Instant.now();
  }

  public static StockMovement initialStock(UUID productId, int units) {
    return new StockMovement(productId, units, MovementReason.INITIAL_STOCK, productId);
  }

  public static StockMovement sale(UUID productId, int units, UUID saleId) {
    return new StockMovement(productId, -units, MovementReason.SALE, saleId);
  }

  public static StockMovement receipt(UUID productId, int units, UUID receiptId) {
    return new StockMovement(productId, units, MovementReason.RECEIPT, receiptId);
  }

  public UUID getProductId() {
    return productId;
  }

  public int getDelta() {
    return delta;
  }

  public MovementReason getReason() {
    return reason;
  }
}
