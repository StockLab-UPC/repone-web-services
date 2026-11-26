package pe.stocklab.repone.inventory.domain.model.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

/** Supplier that usually brings a product (US13). supplier_id is a logical reference. */
@Entity
@Table(name = "product_suppliers")
public class ProductSupplier {

  @Id
  @Column(name = "product_id")
  private UUID productId;

  @Column(name = "supplier_id", nullable = false)
  private UUID supplierId;

  @Column(name = "assigned_at", nullable = false)
  private Instant assignedAt;

  protected ProductSupplier() {}

  public ProductSupplier(UUID productId, UUID supplierId) {
    this.productId = productId;
    assignTo(supplierId);
  }

  public void assignTo(UUID supplierId) {
    this.supplierId = supplierId;
    this.assignedAt = Instant.now();
  }

  public UUID getProductId() {
    return productId;
  }

  public UUID getSupplierId() {
    return supplierId;
  }
}
