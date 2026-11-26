package pe.stocklab.repone.replenishment.infrastructure.config;

import java.time.Clock;
import java.util.List;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import pe.stocklab.repone.replenishment.domain.policies.FourWeekAveragePolicy;
import pe.stocklab.repone.replenishment.domain.policies.ReplenishmentPolicies;
import pe.stocklab.repone.replenishment.domain.policies.ReplenishmentPolicy;
import pe.stocklab.repone.replenishment.domain.services.BusinessCalendar;

/** Wires the plain domain classes; a new policy only needs another ReplenishmentPolicy bean. */
@Configuration
@EnableScheduling
class DomainConfiguration {

  @Bean
  Clock clock() {
    return Clock.systemUTC();
  }

  @Bean
  BusinessCalendar businessCalendar(Clock clock) {
    return new BusinessCalendar(clock);
  }

  @Bean
  ReplenishmentPolicy fourWeekAveragePolicy() {
    return new FourWeekAveragePolicy();
  }

  @Bean
  ReplenishmentPolicies replenishmentPolicies(List<ReplenishmentPolicy> policies) {
    return new ReplenishmentPolicies(policies);
  }
}
