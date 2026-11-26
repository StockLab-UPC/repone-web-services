package pe.stocklab.repone.replenishment.domain.model.entities;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.hibernate.annotations.ListIndexBase;
import pe.stocklab.repone.replenishment.domain.model.aggregates.Order;
import pe.stocklab.repone.replenishment.domain.model.valueobjects.ReceiptLine;

/** Goods received for an order (US16). Its id comes from the client, so it is applied once. */
@Entity
@Table(name = "receipts")
public class Receipt {

  private static final String CONFIRMED = "CONFIRMED";
  private static final String PENDING = "PENDING";

  @Id private UUID id;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "order_id", nullable = false)
  private Order order;

  @Column(nullable = false, length = 30)
  private String status;

  @Column(name = "received_at", nullable = false)
  private Instant receivedAt;

  @ElementCollection(fetch = FetchType.EAGER)
  @CollectionTable(name = "receipt_lines", joinColumns = @JoinColumn(name = "receipt_id"))
  @OrderColumn(name = "line_no")
  @ListIndexBase(1)
  private List<ReceiptLine> lines = new ArrayList<>();

  protected Receipt() {}

  public Receipt(UUID id, Order order, List<ReceiptLine> lines, Instant receivedAt) {
    this.id = id;
    this.order = order;
    this.status = PENDING;
    this.lines = new ArrayList<>(lines);
    this.receivedAt = receivedAt;
  }

  public String getStatus() { return status; }

  public boolean isPending() { return PENDING.equals(status); }

  public void confirm() { status = CONFIRMED; }

  public UUID getId() {
    return id;
  }

  public Instant getReceivedAt() {
    return receivedAt;
  }

  public List<ReceiptLine> getLines() {
    return List.copyOf(lines);
  }
}
