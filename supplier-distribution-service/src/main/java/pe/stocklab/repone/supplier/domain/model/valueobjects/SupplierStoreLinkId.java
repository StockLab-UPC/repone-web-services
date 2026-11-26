package pe.stocklab.repone.supplier.domain.model.valueobjects;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.io.Serializable;
import java.util.UUID;

/** Composite key (supplier_id, store_id) of the link between a supplier and a store. */
@Embeddable
public record SupplierStoreLinkId(
    @Column(name = "supplier_id", nullable = false) UUID supplierId,
    @Column(name = "store_id", nullable = false) UUID storeId)
    implements Serializable {}
