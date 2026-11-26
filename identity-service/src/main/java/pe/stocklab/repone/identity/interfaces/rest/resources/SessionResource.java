package pe.stocklab.repone.identity.interfaces.rest.resources;

import java.time.Instant;
import java.util.List;

public record SessionResource(
    String token,
    String tokenType,
    Instant expiresAt,
    UserResource user,
    List<StoreResource> stores,
    List<SupplierResource> suppliers) {}
