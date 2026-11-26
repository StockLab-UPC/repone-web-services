package pe.stocklab.repone.analytics.domain.services;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import pe.stocklab.repone.analytics.domain.model.valueobjects.RotationReport;
import pe.stocklab.repone.analytics.domain.model.valueobjects.StoreAtRisk;
import pe.stocklab.repone.analytics.domain.model.views.ProductSalesSnapshot;

class RotationReportCalculatorTest {

  private static final UUID SUPPLIER = UUID.randomUUID();
  private static final LocalDate TO = LocalDate.of(2026, 11, 9);
  private static final LocalDate FROM = TO.minusDays(27);
  private static final UUID ROSA = UUID.randomUUID();
  private static final UUID JORGE = UUID.randomUUID();

  @Test
  void groupsTheUnitsByZoneAndPerWeek() {
    RotationReport report =
        calculate(
            snapshot(ROSA, "San Juan de Lurigancho", "Aceite Primor 1L", 4, 6, 28),
            snapshot(ROSA, "San Juan de Lurigancho", "Arroz Costeño 1kg", 30, 10, 12),
            snapshot(JORGE, "Comas", "Aceite Primor 1L", 30, 6, 14));

    assertThat(report.zones()).hasSize(2);
    assertThat(report.zones().get(0).zone()).isEqualTo("San Juan de Lurigancho");
    assertThat(report.zones().get(0).unitsSold()).isEqualTo(40);
    assertThat(report.zones().get(0).stores()).isEqualTo(1);
    assertThat(report.zones().get(0).weeklyUnits()).isEqualByComparingTo("10.0");
    assertThat(report.zones().get(1).weeklyUnits()).isEqualByComparingTo("3.5");
  }

  @Test
  void addsTheSameProductOfDifferentStores() {
    RotationReport report =
        calculate(
            snapshot(ROSA, "San Juan de Lurigancho", "Aceite Primor 1L", 4, 6, 28),
            snapshot(JORGE, "Comas", "Aceite Primor 1L", 30, 6, 14));

    assertThat(report.products())
        .singleElement()
        .satisfies(
            product -> {
              assertThat(product.unitsSold()).isEqualTo(42);
              assertThat(product.weeklyUnits()).isEqualByComparingTo("10.5");
            });
  }

  @Test
  void putsTheShortestCoverFirstAndProductsWithoutSalesLast() {
    RotationReport report =
        calculate(
            snapshot(JORGE, "Comas", "Aceite Primor 1L", 30, 6, 14),
            snapshot(ROSA, "San Juan de Lurigancho", "Galletas Soda", 0, 10, 0),
            snapshot(ROSA, "San Juan de Lurigancho", "Aceite Primor 1L", 4, 6, 28),
            snapshot(JORGE, "Comas", "Azúcar rubia 1kg", 40, 5, 0));

    List<StoreAtRisk> risks = report.storesAtRisk();
    assertThat(risks)
        .extracting(StoreAtRisk::productName)
        .containsExactly("Aceite Primor 1L", "Aceite Primor 1L", "Galletas Soda");
    assertThat(risks.get(0).daysOfCover()).isEqualByComparingTo("4.0");
    assertThat(risks.get(0).dailyUnits()).isEqualByComparingTo("1.00");
    assertThat(risks.get(1).daysOfCover()).isEqualByComparingTo("60.0");
    assertThat(risks.get(2).daysOfCover()).isNull();
  }

  @Test
  void ignoresProductsWithUnknownStockAndKeepsTwentyAtMost() {
    List<ProductSalesSnapshot> snapshots = new ArrayList<>();
    snapshots.add(snapshot(ROSA, null, "Sin stock conocido", null, 6, 5));
    for (int i = 0; i < 25; i++) {
      snapshots.add(snapshot(UUID.randomUUID(), "Comas", "Producto " + i, i + 1, 0, 7));
    }

    RotationReport report = RotationReportCalculator.calculate(SUPPLIER, FROM, TO, 4, snapshots);

    assertThat(report.storesAtRisk()).hasSize(RotationReportCalculator.MAX_STORES_AT_RISK);
    assertThat(report.storesAtRisk().get(0).stock()).isEqualTo(1);
    assertThat(report.zones()).extracting(zone -> zone.zone()).contains("Sin zona");
  }

  private static RotationReport calculate(ProductSalesSnapshot... snapshots) {
    return RotationReportCalculator.calculate(SUPPLIER, FROM, TO, 4, List.of(snapshots));
  }

  private static ProductSalesSnapshot snapshot(
      UUID storeId, String zone, String product, Integer stock, int reorderPoint, int units) {
    return new ProductSalesSnapshot(
        storeId,
        "Store " + storeId,
        zone,
        UUID.randomUUID(),
        product.toUpperCase(),
        product,
        stock,
        reorderPoint,
        units,
        new BigDecimal("11.90").multiply(BigDecimal.valueOf(units)));
  }
}
