package pe.stocklab.repone.identity.domain.model.entities;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import pe.stocklab.repone.identity.domain.model.valueobjects.MembershipId;
import pe.stocklab.repone.identity.domain.model.valueobjects.StoreRole;

/** Grants a user access to a store. Every microservice checks it before touching store data. */
@Entity
@Table(name = "memberships")
public class Membership {

  @EmbeddedId private MembershipId id;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 30)
  private StoreRole role;

  @Column(nullable = false)
  private boolean active;

  protected Membership() {}

  public MembershipId getId() {
    return id;
  }

  public StoreRole getRole() {
    return role;
  }

  public boolean isActive() {
    return active;
  }
}
