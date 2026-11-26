package pe.stocklab.repone.replenishment.application.commandservices;

import java.math.BigDecimal;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.stocklab.repone.replenishment.domain.model.entities.StoreSettings;
import pe.stocklab.repone.replenishment.domain.policies.FourWeekAveragePolicy;
import pe.stocklab.repone.replenishment.domain.policies.ReplenishmentPolicies;
import pe.stocklab.repone.replenishment.domain.repositories.StoreSettingsRepository;
import pe.stocklab.repone.shared.domain.DomainRuleViolationException;

/** Changes the coverage, the safety stock or the policy of a store (Strategy, QA07). */
@Service
public class StoreSettingsCommandService {

  private final StoreSettingsRepository settingsRepository;
  private final ReplenishmentPolicies policies;

  public StoreSettingsCommandService(
      StoreSettingsRepository settingsRepository, ReplenishmentPolicies policies) {
    this.settingsRepository = settingsRepository;
    this.policies = policies;
  }

  @Transactional
  public StoreSettings update(
      UUID storeId, int coverageDays, BigDecimal safetyDays, String policy) {
    String policyName = policy == null || policy.isBlank() ? FourWeekAveragePolicy.NAME : policy;
    if (!policies.exists(policyName)) {
      throw new DomainRuleViolationException(
          "La política de reposición " + policyName + " no existe");
    }
    StoreSettings settings =
        settingsRepository.findByStoreId(storeId).orElseGet(() -> StoreSettings.defaults(storeId));
    settings.change(coverageDays, safetyDays, policyName);
    return settingsRepository.save(settings);
  }
}
