package pe.stocklab.repone.replenishment.domain.policies;

import java.math.BigDecimal;
import java.math.RoundingMode;
import pe.stocklab.repone.replenishment.domain.model.valueobjects.RecommendationStatus;
import pe.stocklab.repone.replenishment.domain.model.valueobjects.ReplenishmentInput;
import pe.stocklab.repone.replenishment.domain.model.valueobjects.Suggestion;

/**
 * Initial rule of the report (US07, US08). The weekly rate is the units sold in the four complete
 * weeks before the current one divided by four; with fewer than four weeks of history the product
 * is still learning. Suggested = ceil(max(0, rate / 7 x (coverage + safety days) - stock -
 * pending)).
 */
public class FourWeekAveragePolicy implements ReplenishmentPolicy {

  public static final String NAME = "FOUR_WEEK_AVERAGE";
  public static final int REQUIRED_WEEKS = 4;
  private static final BigDecimal DAYS_PER_WEEK = BigDecimal.valueOf(7);

  @Override
  public String name() {
    return NAME;
  }

  @Override
  public Suggestion suggest(ReplenishmentInput input) {
    BigDecimal weeklyRate =
        BigDecimal.valueOf(input.unitsSoldLastFourWeeks())
            .divide(BigDecimal.valueOf(REQUIRED_WEEKS), 2, RoundingMode.HALF_UP);
    if (input.historyWeeks() < REQUIRED_WEEKS) {
      return new Suggestion(
          RecommendationStatus.LEARNING,
          weeklyRate,
          0,
          REQUIRED_WEEKS - Math.max(0, input.historyWeeks()));
    }
    BigDecimal days = BigDecimal.valueOf(input.coverageDays()).add(input.safetyDays());
    BigDecimal demand = weeklyRate.multiply(days).divide(DAYS_PER_WEEK, 6, RoundingMode.HALF_UP);
    BigDecimal missing =
        demand.subtract(BigDecimal.valueOf((long) input.stock() + input.pendingQuantity()));
    int suggested =
        missing.signum() <= 0 ? 0 : missing.setScale(0, RoundingMode.CEILING).intValue();
    return new Suggestion(RecommendationStatus.READY, weeklyRate, suggested, 0);
  }
}
