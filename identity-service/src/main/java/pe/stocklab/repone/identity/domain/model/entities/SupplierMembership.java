package pe.stocklab.repone.identity.domain.model.entities;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import pe.stocklab.repone.identity.domain.model.valueobjects.SupplierMembershipId;
import pe.stocklab.repone.identity.domain.model.valueobjects.SupplierRole;

/**
 * Grants a distributor executive access to the supplier panel (US17, US18). The supplier itself
 * belongs to Supplier &amp; Distribution; here only its id and display name are kept.
 */
@Entity
@Table(name = "supplier_memberships")
public class SupplierMembership {

  @EmbeddedId private SupplierMembershipId id;

  @Column(name = "supplier_name", nullable = false, length = 150)
  private String supplierName;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 30)
  private SupplierRole role;

  @Column(nullable = false)
  private boolean active;

  protected SupplierMembership() {}

  public SupplierMembershipId getId() {
    return id;
  }

  public String getSupplierName() {
    return supplierName;
  }

  public SupplierRole getRole() {
    return role;
  }

  public boolean isActive() {
    return active;
  }
}
