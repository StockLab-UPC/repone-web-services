package pe.stocklab.repone.replenishment.domain.model.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * Suggestion as it was when the owner adjusted it (recommendations table). Together with the
 * adjustment it shows how far the owner moved from the rule, to improve later suggestions.
 */
@Entity
@Table(name = "recommendations")
public class RecommendationSnapshot {

  @Id private UUID id;

  @Column(name = "store_id", nullable = false)
  private UUID storeId;

  @Column(name = "product_id", nullable = false)
  private UUID productId;

  @Column(name = "weekly_rate", nullable = false, precision = 12, scale = 3)
  private BigDecimal weeklyRate;

  @Column(name = "suggested_quantity", nullable = false)
  private int suggestedQuantity;

  @Column(name = "generated_at", nullable = false)
  private Instant generatedAt;

  @Column(name = "source_version", nullable = false)
  private long sourceVersion;

  protected RecommendationSnapshot() {}

  public RecommendationSnapshot(
      UUID storeId, UUID productId, BigDecimal weeklyRate, int suggestedQuantity, Instant at) {
    this.id = UUID.randomUUID();
    this.storeId = storeId;
    this.productId = productId;
    this.weeklyRate = weeklyRate;
    this.suggestedQuantity = suggestedQuantity;
    this.generatedAt = at;
  }

  public UUID getId() {
    return id;
  }

  public int getSuggestedQuantity() {
    return suggestedQuantity;
  }
}
