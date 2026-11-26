package pe.stocklab.repone.replenishment.domain.model.valueobjects;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.io.Serializable;
import java.util.UUID;

@Embeddable
public record OrderLineId(
    @Column(name = "order_id") UUID orderId, @Column(name = "line_no") int lineNo)
    implements Serializable {}
