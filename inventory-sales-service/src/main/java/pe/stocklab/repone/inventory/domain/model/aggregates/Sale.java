package pe.stocklab.repone.inventory.domain.model.aggregates;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;
import org.hibernate.annotations.ListIndexBase;
import pe.stocklab.repone.inventory.domain.model.events.SaleRegistered;
import pe.stocklab.repone.inventory.domain.model.valueobjects.SaleLine;
import pe.stocklab.repone.inventory.domain.model.valueobjects.SaleStatus;
import pe.stocklab.repone.shared.domain.AggregateRoot;

/**
 * Sale registered by a store (US04). The pair (storeId, clientSaleId) identifies it, so the same
 * sale sent twice by the app is confirmed only once.
 */
@Entity
@Table(name = "sales")
public class Sale extends AggregateRoot {

  @Id private UUID id;

  @Column(name = "store_id", nullable = false)
  private UUID storeId;

  @Column(name = "client_sale_id", nullable = false)
  private UUID clientSaleId;

  @Column(name = "device_id")
  private UUID deviceId;

  @Column(name = "sold_at", nullable = false)
  private Instant soldAt;

  @Column(name = "synced_at")
  private Instant syncedAt;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 30)
  private SaleStatus status;

  @ElementCollection(fetch = FetchType.EAGER)
  @CollectionTable(name = "sale_lines", joinColumns = @JoinColumn(name = "sale_id"))
  @OrderColumn(name = "line_no")
  @ListIndexBase(1)
  private List<SaleLine> lines = new ArrayList<>();

  protected Sale() {}

  /** Use {@code SaleFactory}, which validates the lines before building the sale. */
  public Sale(UUID storeId, UUID clientSaleId, UUID deviceId, Instant soldAt, List<SaleLine> lines) {
    this.id = UUID.randomUUID();
    this.storeId = storeId;
    this.clientSaleId = clientSaleId;
    this.deviceId = deviceId;
    this.soldAt = soldAt;
    this.status = SaleStatus.CONFIRMED;
    this.lines = new ArrayList<>(lines);
    registerEvent(SaleRegistered.from(this));
  }

  /** Records when a sale registered without internet reached the server. */
  public void markSynced(Instant syncedAt) {
    this.syncedAt = syncedAt;
  }

  public BigDecimal total() {
    return lines.stream()
        .map(SaleLine::subtotal)
        .reduce(BigDecimal.ZERO, BigDecimal::add)
        .setScale(2, RoundingMode.HALF_UP);
  }

  /** Units sold of each product, sorted by product id so stock rows are locked in that order. */
  public Map<UUID, Integer> unitsByProduct() {
    Map<UUID, Integer> units = new TreeMap<>();
    lines.forEach(line -> units.merge(line.productId(), line.quantity(), Integer::sum));
    return units;
  }

  public UUID getId() {
    return id;
  }

  public UUID getStoreId() {
    return storeId;
  }

  public UUID getClientSaleId() {
    return clientSaleId;
  }

  public UUID getDeviceId() {
    return deviceId;
  }

  public Instant getSoldAt() {
    return soldAt;
  }

  public SaleStatus getStatus() {
    return status;
  }

  public List<SaleLine> getLines() {
    return List.copyOf(lines);
  }
}
