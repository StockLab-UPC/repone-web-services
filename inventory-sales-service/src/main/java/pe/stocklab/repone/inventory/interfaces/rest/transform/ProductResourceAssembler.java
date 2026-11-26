package pe.stocklab.repone.inventory.interfaces.rest.transform;

import java.util.UUID;
import pe.stocklab.repone.inventory.application.commandservices.RegisterProductCommand;
import pe.stocklab.repone.inventory.domain.model.views.ProductStockView;
import pe.stocklab.repone.inventory.interfaces.rest.resources.ProductResource;
import pe.stocklab.repone.inventory.interfaces.rest.resources.RegisterProductResource;

public final class ProductResourceAssembler {

  private ProductResourceAssembler() {}

  public static RegisterProductCommand toCommand(UUID storeId, RegisterProductResource resource) {
    return new RegisterProductCommand(
        storeId,
        resource.sku(),
        resource.barcode(),
        resource.name(),
        resource.price(),
        resource.initialStock(),
        resource.reorderPoint());
  }

  public static ProductResource toResource(ProductStockView view) {
    return new ProductResource(
        view.id(),
        view.sku(),
        view.barcode(),
        view.name(),
        view.price(),
        view.quantity(),
        view.reorderPoint(),
        view.lowStock(),
        view.supplierId());
  }
}
