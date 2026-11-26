package pe.stocklab.repone.replenishment.domain.model.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;
import pe.stocklab.repone.shared.domain.DomainRuleViolationException;

/**
 * US09: quantity approved by the owner instead of the suggested one. It stays active until an
 * order with the product is generated or the owner goes back to the suggestion.
 */
@Entity
@Table(name = "suggestion_adjustments")
public class SuggestionAdjustment {

  @Id private UUID id;

  @Column(name = "recommendation_id", nullable = false)
  private UUID recommendationId;

  @Column(name = "store_id", nullable = false)
  private UUID storeId;

  @Column(name = "product_id", nullable = false)
  private UUID productId;

  @Column(name = "original_quantity", nullable = false)
  private int originalQuantity;

  @Column(name = "approved_quantity", nullable = false)
  private int approvedQuantity;

  @Column(name = "actor_user_id", nullable = false)
  private UUID actorUserId;

  @Column(name = "created_at", nullable = false)
  private Instant createdAt;

  @Column(name = "cleared_at")
  private Instant clearedAt;

  protected SuggestionAdjustment() {}

  public SuggestionAdjustment(
      RecommendationSnapshot recommendation,
      UUID storeId,
      UUID productId,
      int approvedQuantity,
      UUID actorUserId,
      Instant at) {
    if (approvedQuantity < 0) {
      throw new DomainRuleViolationException("La cantidad aprobada no puede ser negativa");
    }
    this.id = UUID.randomUUID();
    this.recommendationId = recommendation.getId();
    this.storeId = storeId;
    this.productId = productId;
    this.originalQuantity = recommendation.getSuggestedQuantity();
    this.approvedQuantity = approvedQuantity;
    this.actorUserId = actorUserId;
    this.createdAt = at;
  }

  public void clear(Instant at) {
    if (clearedAt == null) {
      clearedAt = at;
    }
  }

  public UUID getProductId() {
    return productId;
  }

  public int getOriginalQuantity() {
    return originalQuantity;
  }

  public int getApprovedQuantity() {
    return approvedQuantity;
  }
}
