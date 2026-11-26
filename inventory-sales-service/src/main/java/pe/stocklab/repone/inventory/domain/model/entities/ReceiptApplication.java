package pe.stocklab.repone.inventory.domain.model.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

/** Proof that a receipt already raised the stock, so it is applied exactly once (QA06). */
@Entity
@Table(name = "receipt_applications")
public class ReceiptApplication {

  @Id
  @Column(name = "receipt_id")
  private UUID receiptId;

  @Column(name = "order_id", nullable = false)
  private UUID orderId;

  @Column(name = "applied_at", nullable = false)
  private Instant appliedAt;

  protected ReceiptApplication() {}

  public ReceiptApplication(UUID receiptId, UUID orderId) {
    this.receiptId = receiptId;
    this.orderId = orderId;
    this.appliedAt = Instant.now();
  }

  public UUID getReceiptId() {
    return receiptId;
  }
}
