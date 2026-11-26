package pe.stocklab.repone.identity.interfaces.rest.transform;

import pe.stocklab.repone.identity.domain.model.valueobjects.StoreAccess;
import pe.stocklab.repone.identity.interfaces.rest.resources.StoreResource;

public final class StoreResourceAssembler {

  private StoreResourceAssembler() {}

  public static StoreResource toResource(StoreAccess access) {
    return new StoreResource(access.storeId(), access.name(), access.zone(), access.role().name());
  }
}
