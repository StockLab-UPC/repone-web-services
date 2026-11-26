package pe.stocklab.repone.inventory.domain.model.valueobjects;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.io.Serializable;
import java.util.UUID;

/** Composite key (store_id, supplier_id) of a supplier linked to a store. */
@Embeddable
public record StoreSupplierId(
    @Column(name = "store_id", nullable = false) UUID storeId,
    @Column(name = "supplier_id", nullable = false) UUID supplierId)
    implements Serializable {}
