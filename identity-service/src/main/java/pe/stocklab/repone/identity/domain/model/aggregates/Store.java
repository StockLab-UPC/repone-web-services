package pe.stocklab.repone.identity.domain.model.aggregates;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.UUID;
import pe.stocklab.repone.shared.domain.AggregateRoot;

/** Bodega or minimarket. Its id is the storeId that the other contexts use as logical reference. */
@Entity
@Table(name = "stores")
public class Store extends AggregateRoot {

  @Id private UUID id;

  @Column(nullable = false, length = 120)
  private String name;

  @Column(nullable = false, length = 100)
  private String zone;

  @Column(name = "owner_user_id", nullable = false)
  private UUID ownerUserId;

  protected Store() {}

  public UUID getId() {
    return id;
  }

  public String getName() {
    return name;
  }

  public String getZone() {
    return zone;
  }

  public UUID getOwnerUserId() {
    return ownerUserId;
  }
}
