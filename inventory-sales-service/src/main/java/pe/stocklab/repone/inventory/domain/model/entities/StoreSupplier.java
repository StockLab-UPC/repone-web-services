package pe.stocklab.repone.inventory.domain.model.entities;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import pe.stocklab.repone.inventory.domain.model.valueobjects.StoreSupplierId;

/**
 * Local copy of the suppliers linked to a store, filled from SupplierLinked events. It lets this
 * service validate a product-supplier assignment without calling Supplier &amp; Distribution.
 */
@Entity
@Table(name = "store_suppliers")
public class StoreSupplier {

  @EmbeddedId private StoreSupplierId id;

  @Column(nullable = false, length = 150)
  private String name;

  @Column(nullable = false)
  private boolean registered;

  protected StoreSupplier() {}

  public StoreSupplier(StoreSupplierId id, String name, boolean registered) {
    this.id = id;
    update(name, registered);
  }

  public void update(String name, boolean registered) {
    this.name = name;
    this.registered = registered;
  }

  public StoreSupplierId getId() {
    return id;
  }

  public String getName() {
    return name;
  }
}
