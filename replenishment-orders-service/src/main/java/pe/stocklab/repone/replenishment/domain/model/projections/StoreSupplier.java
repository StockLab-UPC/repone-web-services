package pe.stocklab.repone.replenishment.domain.model.projections;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

/** Supplier linked to a store, copied from the SupplierLinked events of Supplier & Distribution. */
@Entity
@Table(name = "store_suppliers")
public class StoreSupplier {

  @EmbeddedId private StoreSupplierId id;

  @Column(nullable = false, length = 150)
  private String name;

  @Column(length = 150)
  private String contact;

  @Column(length = 30)
  private String phone;

  @Column(nullable = false)
  private boolean registered;

  @Column(nullable = false)
  private boolean authorized;

  @Column(name = "updated_at", nullable = false)
  private Instant updatedAt;

  protected StoreSupplier() {}

  public StoreSupplier(UUID storeId, UUID supplierId) {
    this.id = new StoreSupplierId(storeId, supplierId);
  }

  public void update(
      String name, String contact, String phone, boolean registered, boolean authorized) {
    this.name = name == null || name.isBlank() ? "Proveedor" : name;
    this.contact = contact;
    this.phone = phone;
    this.registered = registered;
    this.authorized = authorized;
    this.updatedAt = Instant.now();
  }

  /** Orders reach the supplier panel only if it is on the platform and the store authorized it. */
  public boolean receivesOrdersOnPlatform() {
    return registered && authorized;
  }

  public UUID getSupplierId() {
    return id.supplierId();
  }

  public String getName() {
    return name;
  }

  public String getPhone() {
    return phone;
  }

  public boolean isRegistered() {
    return registered;
  }
}
