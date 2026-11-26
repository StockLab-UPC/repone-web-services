package pe.stocklab.repone.identity.domain.repositories;

import java.util.List;
import java.util.UUID;
import pe.stocklab.repone.identity.domain.model.valueobjects.SupplierAccess;

public interface SupplierMembershipRepository {

  List<SupplierAccess> findActiveSupplierAccessByUserId(UUID userId);
}
