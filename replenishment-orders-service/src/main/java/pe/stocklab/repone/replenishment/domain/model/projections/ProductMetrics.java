package pe.stocklab.repone.replenishment.domain.model.projections;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Local copy of a product of Inventory & Sales, built from its events (product_metrics). The
 * replenishment rules read it instead of calling Inventory & Sales (Iteration 3, QA07).
 */
@Entity
@Table(name = "product_metrics")
public class ProductMetrics {

  @Id
  @Column(name = "product_id")
  private UUID productId;

  @Column(name = "store_id", nullable = false)
  private UUID storeId;

  @Column(length = 60)
  private String sku;

  @Column(length = 150)
  private String name;

  @Column(precision = 12, scale = 2)
  private BigDecimal price;

  @Column(name = "supplier_id")
  private UUID supplierId;

  @Column(nullable = false)
  private int stock;

  @Column(name = "reorder_point", nullable = false)
  private int reorderPoint;

  @Column(name = "low_stock", nullable = false)
  private boolean lowStock;

  @Column(name = "low_stock_episodes", nullable = false)
  private int lowStockEpisodes;

  @Column(name = "first_sale_on")
  private LocalDate firstSaleOn;

  @Column(name = "updated_at", nullable = false)
  private Instant updatedAt;

  protected ProductMetrics() {}

  /** A product known only by id, for events that arrive before ProductRegistered. */
  public ProductMetrics(UUID storeId, UUID productId) {
    this.storeId = storeId;
    this.productId = productId;
    this.updatedAt = Instant.now();
  }

  public void describe(String sku, String name, BigDecimal price) {
    this.sku = sku;
    this.name = name;
    this.price = price;
    this.updatedAt = Instant.now();
  }

  public void assignSupplier(UUID supplierId) {
    this.supplierId = supplierId;
    this.updatedAt = Instant.now();
  }

  /**
   * Applies the stock reported by Inventory & Sales.
   *
   * @return true when the product has just reached its reorder point, which starts a new low
   *     stock episode
   */
  public boolean updateStock(int quantity, int reorderPoint, boolean low) {
    boolean startsEpisode = low && !lowStock;
    this.stock = Math.max(0, quantity);
    this.reorderPoint = Math.max(0, reorderPoint);
    this.lowStock = low;
    if (startsEpisode) {
      lowStockEpisodes++;
    }
    this.updatedAt = Instant.now();
    return startsEpisode;
  }

  public void registerSale(LocalDate businessDate) {
    if (firstSaleOn == null || businessDate.isBefore(firstSaleOn)) {
      firstSaleOn = businessDate;
    }
    this.updatedAt = Instant.now();
  }

  /** Name to show to the owner, even when the product was not described yet. */
  public String displayName() {
    if (name != null) {
      return name;
    }
    return sku != null ? sku : "Un producto";
  }

  public UUID getProductId() {
    return productId;
  }

  public UUID getStoreId() {
    return storeId;
  }

  public String getSku() {
    return sku;
  }

  public String getName() {
    return name;
  }

  public BigDecimal getPrice() {
    return price;
  }

  public UUID getSupplierId() {
    return supplierId;
  }

  public int getStock() {
    return stock;
  }

  public int getReorderPoint() {
    return reorderPoint;
  }

  public boolean isLowStock() {
    return lowStock;
  }

  public int getLowStockEpisodes() {
    return lowStockEpisodes;
  }

  public LocalDate getFirstSaleOn() {
    return firstSaleOn;
  }
}
