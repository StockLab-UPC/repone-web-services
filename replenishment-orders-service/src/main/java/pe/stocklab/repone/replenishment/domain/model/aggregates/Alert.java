package pe.stocklab.repone.replenishment.domain.model.aggregates;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;
import pe.stocklab.repone.replenishment.domain.model.valueobjects.AlertType;

/**
 * Persistent alert of a store (US10, US11). The episode key keeps one alert per low stock episode
 * and one per lot about to expire, so the owner is not warned twice about the same thing.
 */
@Entity
@Table(name = "alerts")
public class Alert {

  @Id private UUID id;

  @Column(name = "store_id", nullable = false)
  private UUID storeId;

  @Column(name = "product_id", nullable = false)
  private UUID productId;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 30)
  private AlertType type;

  @Column(name = "episode_key", nullable = false, length = 100)
  private String episodeKey;

  @Column(nullable = false, length = 300)
  private String message;

  @Column(name = "created_at", nullable = false)
  private Instant createdAt;

  @Column(name = "read_at")
  private Instant readAt;

  protected Alert() {}

  public Alert(
      UUID storeId,
      UUID productId,
      AlertType type,
      String episodeKey,
      String message,
      Instant createdAt) {
    this.id = UUID.randomUUID();
    this.storeId = storeId;
    this.productId = productId;
    this.type = type;
    this.episodeKey = episodeKey;
    this.message = message;
    this.createdAt = createdAt;
  }

  public void markRead(Instant at) {
    if (readAt == null) {
      readAt = at;
    }
  }

  public UUID getId() {
    return id;
  }

  public UUID getStoreId() {
    return storeId;
  }

  public UUID getProductId() {
    return productId;
  }

  public AlertType getType() {
    return type;
  }

  public String getEpisodeKey() {
    return episodeKey;
  }

  public String getMessage() {
    return message;
  }

  public Instant getCreatedAt() {
    return createdAt;
  }

  public Instant getReadAt() {
    return readAt;
  }
}
