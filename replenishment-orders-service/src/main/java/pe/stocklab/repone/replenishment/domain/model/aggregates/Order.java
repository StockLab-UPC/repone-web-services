package pe.stocklab.repone.replenishment.domain.model.aggregates;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;
import pe.stocklab.repone.replenishment.domain.exceptions.InvalidOrderOperationException;
import pe.stocklab.repone.replenishment.domain.model.entities.OrderLine;
import pe.stocklab.repone.replenishment.domain.model.entities.Receipt;
import pe.stocklab.repone.replenishment.domain.model.events.OrderCancelled;
import pe.stocklab.repone.replenishment.domain.model.events.OrderSent;
import pe.stocklab.repone.replenishment.domain.model.events.ReceiptConfirmed;
import pe.stocklab.repone.replenishment.domain.model.valueobjects.DraftOrderLine;
import pe.stocklab.repone.replenishment.domain.model.valueobjects.OrderStatus;
import pe.stocklab.repone.replenishment.domain.model.valueobjects.ReceiptLine;
import pe.stocklab.repone.shared.domain.AggregateRoot;

/**
 * Purchase order of a store to one supplier (US13 to US16). Received units never exceed the
 * ordered ones and an order with received units cannot be cancelled to revert the inventory.
 */
@Entity(name = "PurchaseOrder")
@Table(name = "orders")
public class Order extends AggregateRoot {

  @Id private UUID id;

  @Column(name = "store_id", nullable = false)
  private UUID storeId;

  @Column(name = "supplier_id", nullable = false)
  private UUID supplierId;

  @Column(name = "supplier_name", length = 150)
  private String supplierName;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 30)
  private OrderStatus status;

  @Column(name = "issued_at")
  private Instant issuedAt;

  @Column(name = "accepted_at")
  private Instant acceptedAt;

  @Column(name = "cancelled_at")
  private Instant cancelledAt;

  @Version private Long version;

  @OneToMany(
      mappedBy = "order",
      cascade = CascadeType.ALL,
      orphanRemoval = true,
      fetch = FetchType.EAGER)
  @OrderBy("id.lineNo")
  @Fetch(FetchMode.SELECT)
  private List<OrderLine> lines = new ArrayList<>();

  @OneToMany(
      mappedBy = "order",
      cascade = CascadeType.ALL,
      orphanRemoval = true,
      fetch = FetchType.EAGER)
  @Fetch(FetchMode.SELECT)
  private Set<Receipt> receipts = new LinkedHashSet<>();

  protected Order() {}

  /** Use {@code OrderFactory}, which groups the approved lines by supplier. */
  public Order(UUID storeId, UUID supplierId, String supplierName, List<DraftOrderLine> drafts) {
    this.id = UUID.randomUUID();
    this.storeId = storeId;
    this.supplierId = supplierId;
    this.supplierName = supplierName;
    this.status = OrderStatus.DRAFT;
    int lineNo = 1;
    for (DraftOrderLine draft : drafts) {
      lines.add(new OrderLine(this, lineNo++, draft));
    }
  }

  /**
   * US14: issues the order. Only a supplier registered on the platform receives the OrderSent
   * event; the others get the order through WhatsApp. Sending again an issued order does nothing.
   */
  public void send(Instant now, boolean viaPlatform) {
    if (status == OrderStatus.SENT || status == OrderStatus.ACCEPTED) {
      return;
    }
    if (status != OrderStatus.DRAFT) {
      throw new InvalidOrderOperationException(
          "ORDER_NOT_SENDABLE", "El pedido ya no se puede enviar porque está " + label(status));
    }
    status = OrderStatus.SENT;
    issuedAt = now;
    if (viaPlatform) {
      registerEvent(OrderSent.from(this));
    }
  }

  /** US18: the distributor accepted the order in its panel. Repeated acceptances are ignored. */
  public boolean accept(Instant at) {
    if (status != OrderStatus.SENT) {
      return false;
    }
    status = OrderStatus.ACCEPTED;
    acceptedAt = at;
    return true;
  }

  /**
   * US16: applies the units that arrived. A partial receipt keeps the difference as pending; a
   * line cannot receive more than its pending units.
   */
  public Receipt receive(UUID receiptId, Map<UUID, Integer> unitsByProduct, Instant now) {
    if (status != OrderStatus.SENT
        && status != OrderStatus.ACCEPTED
        && status != OrderStatus.PARTIALLY_RECEIVED) {
      throw new InvalidOrderOperationException(
          "ORDER_NOT_RECEIVABLE",
          "No se puede registrar mercadería en un pedido que está " + label(status));
    }
    if (receipts.stream().anyMatch(Receipt::isPending)) {
      throw new InvalidOrderOperationException("RECEIPT_PENDING", "Hay una recepción pendiente de confirmación por inventario");
    }
    List<ReceiptLine> receiptLines = new ArrayList<>();
    for (Map.Entry<UUID, Integer> entry : unitsByProduct.entrySet()) {
      OrderLine line =
          findLine(entry.getKey())
              .orElseThrow(
                  () ->
                      new InvalidOrderOperationException(
                          "PRODUCT_NOT_IN_ORDER", "Uno de los productos no está en el pedido"));
      if (entry.getValue() <= 0) {
        throw new InvalidOrderOperationException(
            "INVALID_RECEIPT", "La cantidad recibida debe ser mayor que cero");
      }
      if (entry.getValue() > line.pendingQuantity()) {
        throw new InvalidOrderOperationException(
            "RECEIPT_EXCEEDS_PENDING",
            "De %s faltaban %d unidades y se quiere registrar %d"
                .formatted(line.getProductName(), line.pendingQuantity(), entry.getValue()));
      }
      receiptLines.add(
          new ReceiptLine(id, line.getLineNo(), line.getProductId(), entry.getValue()));
    }
    Receipt receipt = new Receipt(receiptId, this, receiptLines, now);
    receipts.add(receipt);
    registerEvent(ReceiptConfirmed.from(this, receipt));
    return receipt;
  }

  /** Inventory acknowledges the committed stock movement. Duplicate acknowledgements are harmless. */
  public boolean confirmReceipt(UUID receiptId) {
    Receipt receipt = findReceipt(receiptId).orElseThrow(() -> new IllegalArgumentException("Unknown receipt " + receiptId));
    if (!receipt.isPending()) return false;
    receipt.getLines().forEach(line -> lineNo(line.orderLineNo()).receive(line.quantity()));
    receipt.confirm();
    status = pendingQuantity() == 0 ? OrderStatus.RECEIVED : OrderStatus.PARTIALLY_RECEIVED;
    return true;
  }

  /** Cancels an order while nothing was received; a sent order tells the supplier. */
  public void cancel(Instant now) {
    boolean cancellable =
        (status == OrderStatus.DRAFT
                || status == OrderStatus.SENT
                || status == OrderStatus.ACCEPTED)
            && receipts.isEmpty();
    if (!cancellable) {
      throw new InvalidOrderOperationException(
          "ORDER_NOT_CANCELLABLE", "No se puede cancelar un pedido que está " + label(status));
    }
    status = OrderStatus.CANCELLED;
    cancelledAt = now;
    if (issuedAt != null) {
      registerEvent(new OrderCancelled(storeId, id, supplierId));
    }
  }

  public Optional<Receipt> findReceipt(UUID receiptId) {
    return receipts.stream().filter(receipt -> receipt.getId().equals(receiptId)).findFirst();
  }

  public int pendingQuantity() {
    return lines.stream().mapToInt(OrderLine::pendingQuantity).sum();
  }

  public BigDecimal total() {
    return lines.stream()
        .map(OrderLine::subtotal)
        .reduce(BigDecimal.ZERO, BigDecimal::add)
        .setScale(2, RoundingMode.HALF_UP);
  }

  private Optional<OrderLine> findLine(UUID productId) {
    return lines.stream().filter(line -> line.getProductId().equals(productId)).findFirst();
  }

  private OrderLine lineNo(int lineNo) {
    return lines.stream().filter(line -> line.getLineNo() == lineNo).findFirst().orElseThrow();
  }

  private static String label(OrderStatus status) {
    return switch (status) {
      case DRAFT -> "en borrador";
      case SENT -> "enviado";
      case ACCEPTED -> "aceptado";
      case PARTIALLY_RECEIVED -> "recibido en parte";
      case RECEIVED -> "recibido";
      case CANCELLED -> "cancelado";
    };
  }

  public UUID getId() {
    return id;
  }

  public UUID getStoreId() {
    return storeId;
  }

  public UUID getSupplierId() {
    return supplierId;
  }

  public String getSupplierName() {
    return supplierName;
  }

  public OrderStatus getStatus() {
    return status;
  }

  public Instant getIssuedAt() {
    return issuedAt;
  }

  public Instant getAcceptedAt() {
    return acceptedAt;
  }

  public List<OrderLine> getLines() {
    return List.copyOf(lines);
  }

  /** Receipts in the order they arrived. */
  public List<Receipt> getReceipts() {
    return receipts.stream().sorted(Comparator.comparing(Receipt::getReceivedAt)).toList();
  }
}
