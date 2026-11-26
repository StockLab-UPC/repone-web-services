package pe.stocklab.repone.replenishment.domain.model.projections;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.io.Serializable;
import java.util.UUID;

@Embeddable
public record StoreSupplierId(
    @Column(name = "store_id") UUID storeId, @Column(name = "supplier_id") UUID supplierId)
    implements Serializable {}
