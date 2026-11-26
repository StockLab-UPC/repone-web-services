package pe.stocklab.repone.identity.application.commandservices;

import java.time.Instant;
import java.util.List;
import pe.stocklab.repone.identity.domain.model.aggregates.User;
import pe.stocklab.repone.identity.domain.model.valueobjects.StoreAccess;
import pe.stocklab.repone.identity.domain.model.valueobjects.SupplierAccess;

public record SessionResult(
    String token,
    Instant expiresAt,
    User user,
    List<StoreAccess> stores,
    List<SupplierAccess> suppliers) {}
