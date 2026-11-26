package pe.stocklab.repone.supplier.domain.model.aggregates;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.UUID;
import pe.stocklab.repone.shared.domain.AggregateRoot;
import pe.stocklab.repone.shared.domain.DomainRuleViolationException;

/**
 * Supplier of the stores (US12). A distributor registered on the platform has executives who use
 * the portal (US17, US18). A supplier that is not registered belongs to the store that created it
 * and receives the orders by WhatsApp.
 */
@Entity
@Table(name = "suppliers")
public class Supplier extends AggregateRoot {

  @Id private UUID id;

  @Column(nullable = false, length = 150)
  private String name;

  @Column(length = 150)
  private String contact;

  @Column(length = 30)
  private String phone;

  @Column(nullable = false)
  private boolean registered;

  @Column(name = "owner_store_id")
  private UUID ownerStoreId;

  protected Supplier() {}

  private Supplier(
      String name, String contact, String phone, boolean registered, UUID ownerStoreId) {
    if (name == null || name.isBlank()) {
      throw new DomainRuleViolationException("El nombre del proveedor es obligatorio");
    }
    this.id = UUID.randomUUID();
    this.name = name.trim();
    this.contact = contact == null || contact.isBlank() ? null : contact.trim();
    this.phone = normalizePhone(phone);
    this.registered = registered;
    this.ownerStoreId = ownerStoreId;
  }

  /** Supplier that a store registers by itself because it is not on the platform. */
  public static Supplier ofStore(UUID storeId, String name, String contact, String phone) {
    if (storeId == null) {
      throw new DomainRuleViolationException("El proveedor debe pertenecer a un local");
    }
    return new Supplier(name, contact, phone, false, storeId);
  }

  /** Keeps only digits, the format that WhatsApp links expect (country code included). */
  private static String normalizePhone(String phone) {
    if (phone == null) {
      return null;
    }
    String digits = phone.replaceAll("[^0-9]", "");
    return digits.isEmpty() ? null : digits;
  }

  public UUID getId() {
    return id;
  }

  public String getName() {
    return name;
  }

  public String getContact() {
    return contact;
  }

  public String getPhone() {
    return phone;
  }

  public boolean isRegistered() {
    return registered;
  }

  public UUID getOwnerStoreId() {
    return ownerStoreId;
  }
}
