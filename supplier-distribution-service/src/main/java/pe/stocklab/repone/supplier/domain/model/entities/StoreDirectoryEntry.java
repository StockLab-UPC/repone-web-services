package pe.stocklab.repone.supplier.domain.model.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

/** Copy of the name and zone of a store, kept from the StoreRegistered events of Identity. */
@Entity
@Table(name = "store_directory")
public class StoreDirectoryEntry {

  @Id
  @Column(name = "store_id")
  private UUID storeId;

  @Column(nullable = false, length = 120)
  private String name;

  @Column(nullable = false, length = 100)
  private String zone;

  @Column(name = "updated_at", nullable = false)
  private Instant updatedAt;

  protected StoreDirectoryEntry() {}

  public StoreDirectoryEntry(UUID storeId, String name, String zone) {
    this.storeId = storeId;
    update(name, zone);
  }

  public void update(String name, String zone) {
    this.name = name;
    this.zone = zone;
    this.updatedAt = Instant.now();
  }

  public UUID getStoreId() {
    return storeId;
  }

  public String getName() {
    return name;
  }

  public String getZone() {
    return zone;
  }
}
