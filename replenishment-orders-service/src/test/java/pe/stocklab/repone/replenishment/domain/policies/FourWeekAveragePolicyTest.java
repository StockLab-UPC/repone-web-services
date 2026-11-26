package pe.stocklab.repone.replenishment.domain.policies;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import pe.stocklab.repone.replenishment.domain.model.valueobjects.RecommendationStatus;
import pe.stocklab.repone.replenishment.domain.model.valueobjects.ReplenishmentInput;
import pe.stocklab.repone.replenishment.domain.model.valueobjects.Suggestion;

class FourWeekAveragePolicyTest {

  private static final BigDecimal SAFETY_DAYS = new BigDecimal("1.5");

  private final FourWeekAveragePolicy policy = new FourWeekAveragePolicy();

  @Test
  void reproducesTheExampleOfTheReport() {
    // 28 per week, one week of coverage, safety of 6 units, stock 10 and 8 units already ordered.
    Suggestion suggestion = policy.suggest(new ReplenishmentInput(112, 6, 10, 8, 7, SAFETY_DAYS));

    assertThat(suggestion.status()).isEqualTo(RecommendationStatus.READY);
    assertThat(suggestion.weeklyRate()).isEqualByComparingTo("28");
    assertThat(suggestion.suggestedQuantity()).isEqualTo(16);
  }

  @Test
  void roundsUpToWholeUnits() {
    // 10 per week: 10 / 7 x 8.5 days = 12.14 units, minus 5 in stock = 7.14, so 8 units.
    Suggestion suggestion = policy.suggest(new ReplenishmentInput(40, 4, 5, 0, 7, SAFETY_DAYS));

    assertThat(suggestion.suggestedQuantity()).isEqualTo(8);
  }

  @Test
  void neverSuggestsANegativeQuantity() {
    Suggestion suggestion = policy.suggest(new ReplenishmentInput(28, 10, 500, 20, 7, SAFETY_DAYS));

    assertThat(suggestion.status()).isEqualTo(RecommendationStatus.READY);
    assertThat(suggestion.suggestedQuantity()).isZero();
  }

  @Test
  void keepsLearningWithLessThanFourWeeksOfSales() {
    Suggestion suggestion = policy.suggest(new ReplenishmentInput(30, 3, 0, 0, 7, SAFETY_DAYS));

    assertThat(suggestion.status()).isEqualTo(RecommendationStatus.LEARNING);
    assertThat(suggestion.suggestedQuantity()).isZero();
    assertThat(suggestion.weeksMissing()).isEqualTo(1);
  }

  @Test
  void aProductWithoutSalesNeedsFourWeeks() {
    Suggestion suggestion = policy.suggest(new ReplenishmentInput(0, 0, 3, 0, 7, SAFETY_DAYS));

    assertThat(suggestion.status()).isEqualTo(RecommendationStatus.LEARNING);
    assertThat(suggestion.weeksMissing()).isEqualTo(4);
  }

  @Test
  void usesTheCoverageAndSafetyOfTheStore() {
    // 14 per week = 2 per day; 14 days of coverage and 0 of safety = 28 units, minus 8 in stock.
    Suggestion suggestion =
        policy.suggest(new ReplenishmentInput(56, 8, 8, 0, 14, BigDecimal.ZERO));

    assertThat(suggestion.suggestedQuantity()).isEqualTo(20);
  }
}
