package pe.stocklab.repone.replenishment.application.queryservices;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import pe.stocklab.repone.replenishment.domain.model.valueobjects.RecommendationStatus;
import pe.stocklab.repone.replenishment.domain.model.valueobjects.Suggestion;

class RecommendationExplanationTest {

  @Test
  void explainsTheRateTheStockAndWhatIsAlreadyOrdered() {
    Suggestion suggestion =
        new Suggestion(RecommendationStatus.READY, new BigDecimal("42.00"), 30, 0);

    assertThat(RecommendationCalculator.explanation(suggestion, 8, 0, false))
        .isEqualTo("Vende 42 por semana · le quedan 8");
    assertThat(RecommendationCalculator.explanation(suggestion, 1, 6, false))
        .isEqualTo("Vende 42 por semana · le queda 1 · 6 ya pedidas");
  }

  @Test
  void roundsTheWeeklyRateToWholeUnitsExceptForSlowProducts() {
    assertThat(
            RecommendationCalculator.explanation(
                new Suggestion(RecommendationStatus.READY, new BigDecimal("21.75"), 19, 0),
                8,
                0,
                false))
        .isEqualTo("Vende 22 por semana · le quedan 8");
    assertThat(
            RecommendationCalculator.explanation(
                new Suggestion(RecommendationStatus.READY, new BigDecimal("1.25"), 1, 0),
                0,
                0,
                false))
        .isEqualTo("Vende 1.3 por semana · le quedan 0");
  }

  @Test
  void tellsWhenTheOwnerChangedTheQuantity() {
    Suggestion suggestion = new Suggestion(RecommendationStatus.READY, BigDecimal.TEN, 16, 0);

    assertThat(RecommendationCalculator.explanation(suggestion, 8, 0, true))
        .isEqualTo("Usted lo cambió · sugerido 16");
  }

  @Test
  void tellsHowManyWeeksAreMissing() {
    assertThat(
            RecommendationCalculator.explanation(
                new Suggestion(RecommendationStatus.LEARNING, BigDecimal.ONE, 0, 1), 8, 0, false))
        .isEqualTo("Aprendiendo · falta 1 semana de ventas");
    assertThat(
            RecommendationCalculator.explanation(
                new Suggestion(RecommendationStatus.LEARNING, BigDecimal.ONE, 0, 3), 8, 0, false))
        .isEqualTo("Aprendiendo · faltan 3 semanas de ventas");
  }
}
