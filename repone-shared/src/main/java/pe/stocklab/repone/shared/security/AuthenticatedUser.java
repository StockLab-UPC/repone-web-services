package pe.stocklab.repone.shared.security;

import java.util.Set;
import java.util.UUID;

/**
 * User resolved from a valid access token, with the stores where it has an active membership and
 * the suppliers (distributors) it works for.
 */
public record AuthenticatedUser(
    UUID userId, String email, Set<UUID> storeIds, Set<UUID> supplierIds) {

  public AuthenticatedUser {
    storeIds = storeIds == null ? Set.of() : Set.copyOf(storeIds);
    supplierIds = supplierIds == null ? Set.of() : Set.copyOf(supplierIds);
  }

  public AuthenticatedUser(UUID userId, String email, Set<UUID> storeIds) {
    this(userId, email, storeIds, Set.of());
  }

  public boolean canAccessStore(UUID storeId) {
    return storeIds.contains(storeId);
  }

  public boolean canAccessSupplier(UUID supplierId) {
    return supplierIds.contains(supplierId);
  }
}
