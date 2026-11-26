package pe.stocklab.repone.identity.domain.model.valueobjects;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.io.Serializable;
import java.util.UUID;

/** Composite key (user_id, store_id) of a membership. */
@Embeddable
public record MembershipId(
    @Column(name = "user_id", nullable = false) UUID userId,
    @Column(name = "store_id", nullable = false) UUID storeId)
    implements Serializable {}
