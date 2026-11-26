package pe.stocklab.repone.identity.domain.model.aggregates;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.UUID;
import pe.stocklab.repone.shared.domain.AggregateRoot;

/** Person who signs in to Repone: a store owner, a clerk or a distributor executive. */
@Entity
@Table(name = "users")
public class User extends AggregateRoot {

  @Id private UUID id;

  @Column(nullable = false, unique = true, length = 254)
  private String email;

  @Column(name = "password_hash", nullable = false)
  private String passwordHash;

  @Column(name = "full_name", nullable = false, length = 120)
  private String fullName;

  @Column(nullable = false)
  private boolean active;

  protected User() {}

  public UUID getId() {
    return id;
  }

  public String getEmail() {
    return email;
  }

  public String getPasswordHash() {
    return passwordHash;
  }

  public String getFullName() {
    return fullName;
  }

  public boolean isActive() {
    return active;
  }
}
