package pe.stocklab.repone.replenishment.domain.model.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.UUID;
import pe.stocklab.repone.replenishment.domain.policies.FourWeekAveragePolicy;
import pe.stocklab.repone.shared.domain.DomainRuleViolationException;

/** Coverage horizon, safety stock and policy that a store uses for its suggestions. */
@Entity
@Table(name = "store_settings")
public class StoreSettings {

  public static final int DEFAULT_COVERAGE_DAYS = 7;
  public static final BigDecimal DEFAULT_SAFETY_DAYS = new BigDecimal("1.50");
  private static final int MAX_COVERAGE_DAYS = 60;
  private static final BigDecimal MAX_SAFETY_DAYS = BigDecimal.valueOf(30);

  @Id
  @Column(name = "store_id")
  private UUID storeId;

  @Column(name = "coverage_days", nullable = false)
  private int coverageDays;

  @Column(name = "safety_days", nullable = false, precision = 5, scale = 2)
  private BigDecimal safetyDays;

  @Column(nullable = false, length = 40)
  private String policy;

  @Column(name = "updated_at", nullable = false)
  private Instant updatedAt;

  protected StoreSettings() {}

  public static StoreSettings defaults(UUID storeId) {
    StoreSettings settings = new StoreSettings();
    settings.storeId = storeId;
    settings.coverageDays = DEFAULT_COVERAGE_DAYS;
    settings.safetyDays = DEFAULT_SAFETY_DAYS;
    settings.policy = FourWeekAveragePolicy.NAME;
    settings.updatedAt = Instant.now();
    return settings;
  }

  public void change(int coverageDays, BigDecimal safetyDays, String policy) {
    if (coverageDays < 1 || coverageDays > MAX_COVERAGE_DAYS) {
      throw new DomainRuleViolationException(
          "La cobertura debe estar entre 1 y " + MAX_COVERAGE_DAYS + " días");
    }
    if (safetyDays == null
        || safetyDays.signum() < 0
        || safetyDays.compareTo(MAX_SAFETY_DAYS) > 0) {
      throw new DomainRuleViolationException("El stock de seguridad debe estar entre 0 y 30 días");
    }
    this.coverageDays = coverageDays;
    this.safetyDays = safetyDays.setScale(2, RoundingMode.HALF_UP);
    this.policy = policy;
    this.updatedAt = Instant.now();
  }

  public UUID getStoreId() {
    return storeId;
  }

  public int getCoverageDays() {
    return coverageDays;
  }

  public BigDecimal getSafetyDays() {
    return safetyDays;
  }

  public String getPolicy() {
    return policy;
  }
}
