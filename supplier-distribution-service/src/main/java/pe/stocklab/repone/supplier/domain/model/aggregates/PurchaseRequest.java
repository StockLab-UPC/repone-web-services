package pe.stocklab.repone.supplier.domain.model.aggregates;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import pe.stocklab.repone.shared.domain.AggregateRoot;
import pe.stocklab.repone.shared.domain.DomainRuleViolationException;
import pe.stocklab.repone.supplier.domain.model.events.PurchaseRequestAccepted;
import pe.stocklab.repone.supplier.domain.model.valueobjects.PurchaseRequestLine;
import pe.stocklab.repone.supplier.domain.model.valueobjects.PurchaseRequestLines;
import pe.stocklab.repone.supplier.domain.model.valueobjects.PurchaseRequestStatus;

/**
 * Copy of an order that a store sent to a registered distributor (US18). Its id is the order id
 * of Replenishment, so the same OrderSent event never creates two requests.
 */
@Entity
@Table(name = "purchase_requests")
public class PurchaseRequest extends AggregateRoot {

  @Id
  @Column(name = "order_id")
  private UUID orderId;

  @Column(name = "supplier_id", nullable = false)
  private UUID supplierId;

  @Column(name = "store_id", nullable = false)
  private UUID storeId;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 30)
  private PurchaseRequestStatus status;

  @Column(name = "issued_at", nullable = false)
  private Instant issuedAt;

  @Column(name = "accepted_at")
  private Instant acceptedAt;

  @Column(nullable = false, precision = 12, scale = 2)
  private BigDecimal total;

  @JdbcTypeCode(SqlTypes.JSON)
  @Column(name = "payload", nullable = false, columnDefinition = "jsonb")
  private PurchaseRequestLines lines;

  protected PurchaseRequest() {}

  public PurchaseRequest(
      UUID orderId,
      UUID supplierId,
      UUID storeId,
      Instant issuedAt,
      BigDecimal total,
      List<PurchaseRequestLine> lines) {
    if (lines == null || lines.isEmpty()) {
      throw new DomainRuleViolationException("El pedido debe tener al menos una línea");
    }
    this.orderId = orderId;
    this.supplierId = supplierId;
    this.storeId = storeId;
    this.status = PurchaseRequestStatus.PENDING;
    this.issuedAt = issuedAt;
    this.total = total;
    this.lines = new PurchaseRequestLines(lines);
  }

  /** US18: the executive confirms the order. Accepting it again changes nothing. */
  public boolean accept(Instant at) {
    if (status == PurchaseRequestStatus.ACCEPTED) {
      return false;
    }
    if (status == PurchaseRequestStatus.CANCELLED) {
      throw new DomainRuleViolationException("La bodega canceló este pedido");
    }
    status = PurchaseRequestStatus.ACCEPTED;
    acceptedAt = at;
    registerEvent(new PurchaseRequestAccepted(storeId, orderId, supplierId, at));
    return true;
  }

  /** The store cancelled the order before receiving anything. */
  public boolean cancel() {
    if (status == PurchaseRequestStatus.CANCELLED) {
      return false;
    }
    status = PurchaseRequestStatus.CANCELLED;
    return true;
  }

  public boolean isCancelled() {
    return status == PurchaseRequestStatus.CANCELLED;
  }

  public UUID getOrderId() {
    return orderId;
  }

  public UUID getSupplierId() {
    return supplierId;
  }

  public UUID getStoreId() {
    return storeId;
  }

  public PurchaseRequestStatus getStatus() {
    return status;
  }

  public Instant getIssuedAt() {
    return issuedAt;
  }

  public Instant getAcceptedAt() {
    return acceptedAt;
  }

  public BigDecimal getTotal() {
    return total;
  }

  public List<PurchaseRequestLine> getLines() {
    return lines.lines();
  }
}
