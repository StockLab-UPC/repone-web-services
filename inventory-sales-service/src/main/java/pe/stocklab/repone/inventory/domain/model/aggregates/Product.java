package pe.stocklab.repone.inventory.domain.model.aggregates;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.UUID;
import pe.stocklab.repone.shared.domain.AggregateRoot;
import pe.stocklab.repone.shared.domain.DomainRuleViolationException;

/** Product of the local catalog of one store (US02). The sku is unique inside the store. */
@Entity
@Table(name = "products")
public class Product extends AggregateRoot {

  @Id private UUID id;

  @Column(name = "store_id", nullable = false)
  private UUID storeId;

  @Column(nullable = false, length = 60)
  private String sku;

  @Column(length = 80)
  private String barcode;

  @Column(nullable = false, length = 150)
  private String name;

  @Column(nullable = false, precision = 12, scale = 2)
  private BigDecimal price;

  protected Product() {}

  public Product(UUID storeId, String sku, String barcode, String name, BigDecimal price) {
    if (storeId == null) {
      throw new DomainRuleViolationException("El producto debe pertenecer a un local");
    }
    if (sku == null || sku.isBlank()) {
      throw new DomainRuleViolationException("El código (sku) es obligatorio");
    }
    if (name == null || name.isBlank()) {
      throw new DomainRuleViolationException("El nombre del producto es obligatorio");
    }
    if (price == null || price.signum() < 0) {
      throw new DomainRuleViolationException("El precio no puede ser negativo");
    }
    this.id = UUID.randomUUID();
    this.storeId = storeId;
    this.sku = sku.trim();
    this.barcode = barcode == null || barcode.isBlank() ? null : barcode.trim();
    this.name = name.trim();
    this.price = price.setScale(2, RoundingMode.HALF_UP);
  }

  public UUID getId() {
    return id;
  }

  public UUID getStoreId() {
    return storeId;
  }

  public String getSku() {
    return sku;
  }

  public String getBarcode() {
    return barcode;
  }

  public String getName() {
    return name;
  }

  public BigDecimal getPrice() {
    return price;
  }
}
