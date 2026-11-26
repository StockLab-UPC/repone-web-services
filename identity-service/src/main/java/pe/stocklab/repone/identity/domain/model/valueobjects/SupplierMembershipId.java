package pe.stocklab.repone.identity.domain.model.valueobjects;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.io.Serializable;
import java.util.UUID;

/** Composite key (user_id, supplier_id) of a supplier membership. */
@Embeddable
public record SupplierMembershipId(
    @Column(name = "user_id", nullable = false) UUID userId,
    @Column(name = "supplier_id", nullable = false) UUID supplierId)
    implements Serializable {}
