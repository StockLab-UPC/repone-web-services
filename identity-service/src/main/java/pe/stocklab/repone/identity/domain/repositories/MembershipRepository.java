package pe.stocklab.repone.identity.domain.repositories;

import java.util.List;
import java.util.UUID;
import pe.stocklab.repone.identity.domain.model.valueobjects.StoreAccess;

public interface MembershipRepository {

  List<StoreAccess> findActiveStoreAccessByUserId(UUID userId);
}
