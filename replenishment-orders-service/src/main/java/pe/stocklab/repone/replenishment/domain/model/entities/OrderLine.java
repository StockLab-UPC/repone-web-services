package pe.stocklab.repone.replenishment.domain.model.entities;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.UUID;
import pe.stocklab.repone.replenishment.domain.model.aggregates.Order;
import pe.stocklab.repone.replenishment.domain.model.valueobjects.DraftOrderLine;
import pe.stocklab.repone.replenishment.domain.model.valueobjects.OrderLineId;
import pe.stocklab.repone.shared.domain.DomainRuleViolationException;

/**
 * Product of an order. The name, sku and price are copied, so later catalog changes do not alter
 * an order already issued.
 */
@Entity
@Table(name = "order_lines")
public class OrderLine {

  @EmbeddedId private OrderLineId id;

  @MapsId("orderId")
  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "order_id")
  private Order order;

  @Column(name = "product_id", nullable = false)
  private UUID productId;

  @Column(name = "product_name", nullable = false, length = 150)
  private String productName;

  @Column(length = 60)
  private String sku;

  @Column(nullable = false)
  private int quantity;

  @Column(name = "received_quantity", nullable = false)
  private int receivedQuantity;

  @Column(name = "price_snapshot", nullable = false, precision = 12, scale = 2)
  private BigDecimal priceSnapshot;

  protected OrderLine() {}

  public OrderLine(Order order, int lineNo, DraftOrderLine draft) {
    if (draft.quantity() <= 0) {
      throw new DomainRuleViolationException("La cantidad pedida debe ser mayor que cero");
    }
    this.id = new OrderLineId(order.getId(), lineNo);
    this.order = order;
    this.productId = draft.productId();
    this.productName = draft.productName();
    this.sku = draft.sku();
    this.quantity = draft.quantity();
    this.priceSnapshot =
        (draft.price() == null ? BigDecimal.ZERO : draft.price()).setScale(2, RoundingMode.HALF_UP);
  }

  /** Adds units that arrived; the order checks first that they do not exceed the pending ones. */
  public void receive(int units) {
    if (units <= 0 || units > pendingQuantity()) {
      throw new DomainRuleViolationException("La cantidad recibida no es válida");
    }
    receivedQuantity += units;
  }

  public int pendingQuantity() {
    return quantity - receivedQuantity;
  }

  public BigDecimal subtotal() {
    return priceSnapshot.multiply(BigDecimal.valueOf(quantity));
  }

  public int getLineNo() {
    return id.lineNo();
  }

  public UUID getProductId() {
    return productId;
  }

  public String getProductName() {
    return productName;
  }

  public String getSku() {
    return sku;
  }

  public int getQuantity() {
    return quantity;
  }

  public int getReceivedQuantity() {
    return receivedQuantity;
  }

  public BigDecimal getPriceSnapshot() {
    return priceSnapshot;
  }
}
