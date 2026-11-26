package pe.stocklab.repone.analytics.domain.services;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import pe.stocklab.repone.analytics.domain.model.valueobjects.ProductRotation;
import pe.stocklab.repone.analytics.domain.model.valueobjects.RotationReport;
import pe.stocklab.repone.analytics.domain.model.valueobjects.StoreAtRisk;
import pe.stocklab.repone.analytics.domain.model.valueobjects.ZoneRotation;
import pe.stocklab.repone.analytics.domain.model.views.ProductSalesSnapshot;

/**
 * Builds the rotation panel of a distributor (US17) from the products it sells in its authorized
 * stores. Pure and deterministic, so it is tested without a database.
 *
 * <ul>
 *   <li>weeklyUnits = units sold in the period / weeks
 *   <li>dailyUnits = units sold in the period / (weeks * 7)
 *   <li>daysOfCover = stock / dailyUnits; null when the product did not sell
 * </ul>
 *
 * A store-product pair is at risk when it sold in the period or is at its reorder point; the
 * shortest cover comes first and pairs without sales go last.
 */
public final class RotationReportCalculator {

  public static final int MAX_STORES_AT_RISK = 20;
  static final String UNKNOWN_ZONE = "Sin zona";

  private RotationReportCalculator() {}

  public static RotationReport calculate(
      UUID supplierId,
      LocalDate from,
      LocalDate to,
      int weeks,
      List<ProductSalesSnapshot> snapshots) {
    if (weeks <= 0) {
      throw new IllegalArgumentException("The period must have at least one week");
    }
    return new RotationReport(
        supplierId,
        from,
        to,
        weeks,
        zones(snapshots, weeks),
        products(snapshots, weeks),
        storesAtRisk(snapshots, weeks * 7));
  }

  private static List<ZoneRotation> zones(List<ProductSalesSnapshot> snapshots, int weeks) {
    Map<String, List<ProductSalesSnapshot>> byZone = new LinkedHashMap<>();
    snapshots.forEach(
        snapshot ->
            byZone.computeIfAbsent(zoneOf(snapshot), zone -> new ArrayList<>()).add(snapshot));
    return byZone.entrySet().stream()
        .map(
            entry -> {
              int units = entry.getValue().stream().mapToInt(ProductSalesSnapshot::unitsSold).sum();
              BigDecimal revenue =
                  entry.getValue().stream()
                      .map(ProductSalesSnapshot::revenue)
                      .reduce(BigDecimal.ZERO, BigDecimal::add)
                      .setScale(2, RoundingMode.HALF_UP);
              int stores =
                  (int)
                      entry.getValue().stream()
                          .map(ProductSalesSnapshot::storeId)
                          .distinct()
                          .count();
              return new ZoneRotation(
                  entry.getKey(), stores, units, revenue, perPeriod(units, weeks, 1));
            })
        .sorted(
            Comparator.comparingInt(ZoneRotation::unitsSold)
                .reversed()
                .thenComparing(ZoneRotation::zone))
        .toList();
  }

  private static List<ProductRotation> products(List<ProductSalesSnapshot> snapshots, int weeks) {
    // Each store has its own product ids; the same sku and name is the same product of the brand.
    Map<ProductKey, Integer> unitsByProduct = new LinkedHashMap<>();
    snapshots.forEach(
        snapshot ->
            unitsByProduct.merge(
                new ProductKey(snapshot.sku(), snapshot.productName()),
                snapshot.unitsSold(),
                Integer::sum));
    return unitsByProduct.entrySet().stream()
        .map(
            entry ->
                new ProductRotation(
                    entry.getKey().sku(),
                    entry.getKey().name(),
                    entry.getValue(),
                    perPeriod(entry.getValue(), weeks, 1)))
        .sorted(
            Comparator.comparingInt(ProductRotation::unitsSold)
                .reversed()
                .thenComparing(
                    ProductRotation::productName, Comparator.nullsLast(Comparator.naturalOrder())))
        .toList();
  }

  private static List<StoreAtRisk> storesAtRisk(List<ProductSalesSnapshot> snapshots, int days) {
    return snapshots.stream()
        .filter(snapshot -> snapshot.stock() != null)
        .filter(snapshot -> snapshot.unitsSold() > 0 || atReorderPoint(snapshot))
        .map(snapshot -> atRisk(snapshot, days))
        .sorted(
            Comparator.comparing(
                    StoreAtRisk::daysOfCover, Comparator.nullsLast(Comparator.naturalOrder()))
                .thenComparingInt(StoreAtRisk::stock))
        .limit(MAX_STORES_AT_RISK)
        .toList();
  }

  private static boolean atReorderPoint(ProductSalesSnapshot snapshot) {
    return snapshot.reorderPoint() != null && snapshot.stock() <= snapshot.reorderPoint();
  }

  private static StoreAtRisk atRisk(ProductSalesSnapshot snapshot, int days) {
    int units = snapshot.unitsSold();
    BigDecimal daysOfCover =
        units == 0
            ? null
            : BigDecimal.valueOf((long) snapshot.stock() * days)
                .divide(BigDecimal.valueOf(units), 1, RoundingMode.HALF_UP);
    return new StoreAtRisk(
        snapshot.storeId(),
        snapshot.storeName(),
        zoneOf(snapshot),
        snapshot.productId(),
        snapshot.productName(),
        snapshot.stock(),
        snapshot.reorderPoint(),
        perPeriod(units, days, 2),
        daysOfCover);
  }

  private static String zoneOf(ProductSalesSnapshot snapshot) {
    return Objects.requireNonNullElse(snapshot.zone(), UNKNOWN_ZONE);
  }

  private static BigDecimal perPeriod(int units, int periods, int scale) {
    return BigDecimal.valueOf(units)
        .divide(BigDecimal.valueOf(periods), scale, RoundingMode.HALF_UP);
  }

  private record ProductKey(String sku, String name) {}
}
