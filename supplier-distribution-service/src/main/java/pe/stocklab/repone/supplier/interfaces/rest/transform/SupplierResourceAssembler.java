package pe.stocklab.repone.supplier.interfaces.rest.transform;

import java.util.UUID;
import pe.stocklab.repone.supplier.application.commandservices.RegisterSupplierCommand;
import pe.stocklab.repone.supplier.domain.model.aggregates.Supplier;
import pe.stocklab.repone.supplier.domain.model.views.LinkedSupplierView;
import pe.stocklab.repone.supplier.domain.model.views.PortfolioStoreView;
import pe.stocklab.repone.supplier.interfaces.rest.resources.DirectorySupplierResource;
import pe.stocklab.repone.supplier.interfaces.rest.resources.PortfolioStoreResource;
import pe.stocklab.repone.supplier.interfaces.rest.resources.RegisterSupplierResource;
import pe.stocklab.repone.supplier.interfaces.rest.resources.SupplierProfileResource;
import pe.stocklab.repone.supplier.interfaces.rest.resources.SupplierResource;

public final class SupplierResourceAssembler {

  private SupplierResourceAssembler() {}

  public static RegisterSupplierCommand toCommand(UUID storeId, RegisterSupplierResource resource) {
    return new RegisterSupplierCommand(
        storeId,
        resource.name(),
        resource.contact(),
        resource.phone(),
        resource.platformSupplierId());
  }

  public static SupplierResource toResource(LinkedSupplierView view) {
    return new SupplierResource(
        view.id(), view.name(), view.contact(), view.phone(), view.registered(), view.authorized());
  }

  public static DirectorySupplierResource toDirectoryResource(Supplier supplier) {
    return new DirectorySupplierResource(
        supplier.getId(), supplier.getName(), supplier.getContact());
  }

  public static SupplierProfileResource toProfileResource(Supplier supplier) {
    return new SupplierProfileResource(
        supplier.getId(),
        supplier.getName(),
        supplier.getContact(),
        supplier.getPhone(),
        supplier.isRegistered());
  }

  public static PortfolioStoreResource toPortfolioResource(PortfolioStoreView view) {
    return new PortfolioStoreResource(
        view.storeId(), view.name(), view.zone(), view.authorizedAt());
  }
}
