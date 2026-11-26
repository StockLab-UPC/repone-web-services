package pe.stocklab.repone.analytics.interfaces.rest.transform;

import pe.stocklab.repone.analytics.domain.model.valueobjects.RotationReport;
import pe.stocklab.repone.analytics.interfaces.rest.resources.ProductRotationResource;
import pe.stocklab.repone.analytics.interfaces.rest.resources.RotationResource;
import pe.stocklab.repone.analytics.interfaces.rest.resources.StoreAtRiskResource;
import pe.stocklab.repone.analytics.interfaces.rest.resources.ZoneRotationResource;

public final class RotationResourceAssembler {

  private RotationResourceAssembler() {}

  public static RotationResource toResource(RotationReport report) {
    return new RotationResource(
        report.supplierId(),
        report.from(),
        report.to(),
        report.weeks(),
        report.zones().stream()
            .map(
                zone ->
                    new ZoneRotationResource(
                        zone.zone(),
                        zone.stores(),
                        zone.unitsSold(),
                        zone.revenue(),
                        zone.weeklyUnits()))
            .toList(),
        report.products().stream()
            .map(
                product ->
                    new ProductRotationResource(
                        product.sku(),
                        product.productName(),
                        product.unitsSold(),
                        product.weeklyUnits()))
            .toList(),
        report.storesAtRisk().stream()
            .map(
                risk ->
                    new StoreAtRiskResource(
                        risk.storeId(),
                        risk.storeName(),
                        risk.zone(),
                        risk.productId(),
                        risk.productName(),
                        risk.stock(),
                        risk.reorderPoint(),
                        risk.dailyUnits(),
                        risk.daysOfCover()))
            .toList());
  }
}
