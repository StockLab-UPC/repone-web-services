package pe.stocklab.repone.identity.interfaces.rest.transform;

import pe.stocklab.repone.identity.application.commandservices.SessionResult;
import pe.stocklab.repone.identity.interfaces.rest.resources.SessionResource;
import pe.stocklab.repone.identity.interfaces.rest.resources.UserResource;

public final class SessionResourceAssembler {

  private SessionResourceAssembler() {}

  public static SessionResource toResource(SessionResult result) {
    UserResource user =
        new UserResource(
            result.user().getId(), result.user().getEmail(), result.user().getFullName());
    return new SessionResource(
        result.token(),
        "Bearer",
        result.expiresAt(),
        user,
        result.stores().stream().map(StoreResourceAssembler::toResource).toList(),
        result.suppliers().stream().map(SupplierResourceAssembler::toResource).toList());
  }
}
