package pe.stocklab.repone.replenishment.domain.model.valueobjects;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.util.UUID;

/** Units received of one line of the order. */
@Embeddable
public record ReceiptLine(
    @Column(name = "order_id", nullable = false) UUID orderId,
    @Column(name = "order_line_no", nullable = false) int orderLineNo,
    @Column(name = "product_id", nullable = false) UUID productId,
    @Column(nullable = false) int quantity) {}
