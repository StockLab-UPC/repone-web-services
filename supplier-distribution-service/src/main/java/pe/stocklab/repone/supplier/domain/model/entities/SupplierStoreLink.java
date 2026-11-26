package pe.stocklab.repone.supplier.domain.model.entities;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;
import pe.stocklab.repone.shared.domain.AuditableEntity;
import pe.stocklab.repone.supplier.domain.model.valueobjects.SupplierStoreLinkId;

/**
 * Portfolio of a supplier (QA03): the store authorizes the supplier to receive its orders and to
 * see the rotation of the products assigned to it. Nothing is shared without this link.
 */
@Entity
@Table(name = "supplier_stores")
public class SupplierStoreLink extends AuditableEntity {

  @EmbeddedId private SupplierStoreLinkId id;

  @Column(nullable = false)
  private boolean authorized;

  @Column(name = "authorized_at")
  private Instant authorizedAt;

  protected SupplierStoreLink() {}

  private SupplierStoreLink(UUID supplierId, UUID storeId, Instant authorizedAt) {
    this.id = new SupplierStoreLinkId(supplierId, storeId);
    this.authorized = true;
    this.authorizedAt = authorizedAt;
  }

  public static SupplierStoreLink authorizedBy(UUID storeId, UUID supplierId, Instant at) {
    return new SupplierStoreLink(supplierId, storeId, at);
  }

  public UUID getSupplierId() {
    return id.supplierId();
  }

  public UUID getStoreId() {
    return id.storeId();
  }

  public boolean isAuthorized() {
    return authorized;
  }

  public Instant getAuthorizedAt() {
    return authorizedAt;
  }
}
