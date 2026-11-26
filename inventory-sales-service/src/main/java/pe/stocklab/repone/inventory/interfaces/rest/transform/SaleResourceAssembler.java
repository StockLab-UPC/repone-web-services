package pe.stocklab.repone.inventory.interfaces.rest.transform;

import java.util.List;
import java.util.UUID;
import pe.stocklab.repone.inventory.application.commandservices.RegisterSaleCommand;
import pe.stocklab.repone.inventory.application.commandservices.SyncedSaleResult;
import pe.stocklab.repone.inventory.domain.model.aggregates.Sale;
import pe.stocklab.repone.inventory.domain.model.valueobjects.SaleLine;
import pe.stocklab.repone.inventory.interfaces.rest.resources.RegisterSaleResource;
import pe.stocklab.repone.inventory.interfaces.rest.resources.SaleResource;
import pe.stocklab.repone.inventory.interfaces.rest.resources.SyncSalesResultResource;
import pe.stocklab.repone.inventory.interfaces.rest.resources.SyncedSaleResource;

public final class SaleResourceAssembler {

  private SaleResourceAssembler() {}

  public static RegisterSaleCommand toCommand(UUID storeId, RegisterSaleResource resource) {
    return toCommand(storeId, resource, false);
  }

  public static RegisterSaleCommand toOfflineCommand(UUID storeId, RegisterSaleResource resource) {
    return toCommand(storeId, resource, true);
  }

  private static RegisterSaleCommand toCommand(
      UUID storeId, RegisterSaleResource resource, boolean offline) {
    return new RegisterSaleCommand(
        storeId,
        resource.clientSaleId(),
        resource.deviceId(),
        resource.soldAt().toInstant(),
        resource.lines().stream()
            .map(line -> new SaleLine(line.productId(), line.quantity(), line.unitPrice()))
            .toList(),
        offline);
  }

  public static SyncSalesResultResource toSyncResource(List<SyncedSaleResult> results) {
    List<SyncedSaleResource> resources =
        results.stream()
            .map(
                result ->
                    new SyncedSaleResource(
                        result.clientSaleId(),
                        result.saleId(),
                        result.status(),
                        result.total(),
                        result.code(),
                        result.message()))
            .toList();
    return new SyncSalesResultResource(
        count(results, "SYNCED"), count(results, "CONFLICT"), count(results, "REJECTED"), resources);
  }

  private static int count(List<SyncedSaleResult> results, String status) {
    return (int) results.stream().filter(result -> result.status().equals(status)).count();
  }

  public static SaleResource toResource(Sale sale) {
    return new SaleResource(
        sale.getId(), sale.getClientSaleId(), sale.total(), sale.getStatus().name());
  }
}
