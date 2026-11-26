package pe.stocklab.repone.replenishment.domain.policies;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import pe.stocklab.repone.shared.domain.DomainRuleViolationException;

/** Chooses the replenishment policy configured for a store. */
public class ReplenishmentPolicies {

  private final Map<String, ReplenishmentPolicy> policies;

  public ReplenishmentPolicies(List<ReplenishmentPolicy> policies) {
    this.policies =
        policies.stream()
            .collect(Collectors.toUnmodifiableMap(ReplenishmentPolicy::name, Function.identity()));
  }

  public ReplenishmentPolicy get(String name) {
    ReplenishmentPolicy policy = policies.get(name);
    if (policy == null) {
      throw new DomainRuleViolationException("La política de reposición " + name + " no existe");
    }
    return policy;
  }

  public boolean exists(String name) {
    return policies.containsKey(name);
  }
}
