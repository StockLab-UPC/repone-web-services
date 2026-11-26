package pe.stocklab.repone.replenishment.application.queryservices;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;
import pe.stocklab.repone.replenishment.domain.model.entities.StoreSettings;
import pe.stocklab.repone.replenishment.domain.model.entities.SuggestionAdjustment;
import pe.stocklab.repone.replenishment.domain.model.projections.ProductMetrics;
import pe.stocklab.repone.replenishment.domain.model.projections.StoreSupplier;
import pe.stocklab.repone.replenishment.domain.model.valueobjects.RecommendationStatus;
import pe.stocklab.repone.replenishment.domain.model.valueobjects.ReplenishmentInput;
import pe.stocklab.repone.replenishment.domain.model.valueobjects.Suggestion;
import pe.stocklab.repone.replenishment.domain.model.views.RecommendationView;
import pe.stocklab.repone.replenishment.domain.policies.ReplenishmentPolicies;
import pe.stocklab.repone.replenishment.domain.policies.ReplenishmentPolicy;
import pe.stocklab.repone.replenishment.domain.repositories.DailySalesRepository;
import pe.stocklab.repone.replenishment.domain.repositories.OrderRepository;
import pe.stocklab.repone.replenishment.domain.repositories.ProductMetricsRepository;
import pe.stocklab.repone.replenishment.domain.repositories.StoreSettingsRepository;
import pe.stocklab.repone.replenishment.domain.repositories.StoreSupplierRepository;
import pe.stocklab.repone.replenishment.domain.repositories.SuggestionAdjustmentRepository;
import pe.stocklab.repone.replenishment.domain.services.BusinessCalendar;

/**
 * Gathers the facts of each product (sales of the last four complete weeks, stock, units already
 * ordered, adjustments) and asks the policy of the store for the suggestion.
 */
@Component
public class RecommendationCalculator {

  private final ProductMetricsRepository productRepository;
  private final DailySalesRepository dailySalesRepository;
  private final OrderRepository orderRepository;
  private final SuggestionAdjustmentRepository adjustmentRepository;
  private final StoreSupplierRepository supplierRepository;
  private final StoreSettingsRepository settingsRepository;
  private final ReplenishmentPolicies policies;
  private final BusinessCalendar calendar;

  public RecommendationCalculator(
      ProductMetricsRepository productRepository,
      DailySalesRepository dailySalesRepository,
      OrderRepository orderRepository,
      SuggestionAdjustmentRepository adjustmentRepository,
      StoreSupplierRepository supplierRepository,
      StoreSettingsRepository settingsRepository,
      ReplenishmentPolicies policies,
      BusinessCalendar calendar) {
    this.productRepository = productRepository;
    this.dailySalesRepository = dailySalesRepository;
    this.orderRepository = orderRepository;
    this.adjustmentRepository = adjustmentRepository;
    this.supplierRepository = supplierRepository;
    this.settingsRepository = settingsRepository;
    this.policies = policies;
    this.calendar = calendar;
  }

  public List<RecommendationView> forStore(UUID storeId) {
    return calculate(storeId, productRepository.findAllByStoreId(storeId));
  }

  public Optional<RecommendationView> forProduct(UUID storeId, UUID productId) {
    return calculate(
            storeId, productRepository.findAllByStoreIdAndIdIn(storeId, List.of(productId)))
        .stream()
        .findFirst();
  }

  private List<RecommendationView> calculate(UUID storeId, List<ProductMetrics> products) {
    if (products.isEmpty()) {
      return List.of();
    }
    StoreSettings settings =
        settingsRepository.findByStoreId(storeId).orElseGet(() -> StoreSettings.defaults(storeId));
    ReplenishmentPolicy policy = policies.get(settings.getPolicy());
    LocalDate weekStart = calendar.currentWeekStart();
    Map<UUID, Integer> sold =
        dailySalesRepository.unitsByProduct(storeId, weekStart.minusWeeks(4), weekStart);
    Map<UUID, Integer> pending = orderRepository.pendingUnitsByProduct(storeId);
    Map<UUID, SuggestionAdjustment> adjustments =
        adjustmentRepository.findActiveByStoreId(storeId).stream()
            .collect(
                Collectors.toMap(
                    SuggestionAdjustment::getProductId, Function.identity(), (a, b) -> b));
    Map<UUID, String> supplierNames =
        supplierRepository.findAllByStoreId(storeId).stream()
            .collect(Collectors.toMap(StoreSupplier::getSupplierId, StoreSupplier::getName));
    return products.stream()
        .map(
            product ->
                view(
                    product,
                    policy,
                    settings,
                    sold.getOrDefault(product.getProductId(), 0),
                    pending.getOrDefault(product.getProductId(), 0),
                    adjustments.get(product.getProductId()),
                    supplierNames))
        .toList();
  }

  private RecommendationView view(
      ProductMetrics product,
      ReplenishmentPolicy policy,
      StoreSettings settings,
      int unitsSold,
      int pendingQuantity,
      SuggestionAdjustment adjustment,
      Map<UUID, String> supplierNames) {
    int historyWeeks = calendar.completeWeeksSince(product.getFirstSaleOn());
    Suggestion suggestion =
        policy.suggest(
            new ReplenishmentInput(
                unitsSold,
                historyWeeks,
                product.getStock(),
                pendingQuantity,
                settings.getCoverageDays(),
                settings.getSafetyDays()));
    boolean adjusted = adjustment != null;
    int approved = adjusted ? adjustment.getApprovedQuantity() : suggestion.suggestedQuantity();
    return new RecommendationView(
        product.getProductId(),
        product.getName(),
        product.getSku(),
        product.getSupplierId(),
        product.getSupplierId() == null ? null : supplierNames.get(product.getSupplierId()),
        suggestion.status(),
        suggestion.weeklyRate().setScale(1, RoundingMode.HALF_UP),
        historyWeeks,
        suggestion.weeksMissing(),
        product.getStock(),
        product.getReorderPoint(),
        pendingQuantity,
        suggestion.suggestedQuantity(),
        approved,
        adjusted,
        explanation(suggestion, product.getStock(), pendingQuantity, adjusted));
  }

  /** US08: a sentence that tells where the number comes from. */
  static String explanation(
      Suggestion suggestion, int stock, int pendingQuantity, boolean adjusted) {
    if (adjusted) {
      return "Usted lo cambió · sugerido " + suggestion.suggestedQuantity();
    }
    if (suggestion.status() == RecommendationStatus.LEARNING) {
      int weeks = suggestion.weeksMissing();
      return weeks == 1
          ? "Aprendiendo · falta 1 semana de ventas"
          : "Aprendiendo · faltan " + weeks + " semanas de ventas";
    }
    StringBuilder text =
        new StringBuilder("Vende ")
            .append(number(suggestion.weeklyRate()))
            .append(" por semana · ")
            .append(stock == 1 ? "le queda 1" : "le quedan " + stock);
    if (pendingQuantity > 0) {
      text.append(" · ")
          .append(pendingQuantity)
          .append(pendingQuantity == 1 ? " ya pedida" : " ya pedidas");
    }
    return text.toString();
  }

  /** Whole units read better ("Vende 22 por semana"); slow products keep one decimal. */
  private static String number(BigDecimal value) {
    BigDecimal rounded =
        value.compareTo(BigDecimal.TEN) >= 0
            ? value.setScale(0, RoundingMode.HALF_UP)
            : value.setScale(1, RoundingMode.HALF_UP);
    return rounded.stripTrailingZeros().toPlainString();
  }
}
