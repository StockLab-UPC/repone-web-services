package pe.stocklab.repone.identity.interfaces.rest.transform;

import pe.stocklab.repone.identity.domain.model.valueobjects.SupplierAccess;
import pe.stocklab.repone.identity.interfaces.rest.resources.SupplierResource;

public final class SupplierResourceAssembler {

  private SupplierResourceAssembler() {}

  public static SupplierResource toResource(SupplierAccess access) {
    return new SupplierResource(access.supplierId(), access.name(), access.role().name());
  }
}
