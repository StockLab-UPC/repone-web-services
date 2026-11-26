package pe.stocklab.repone.identity.application.queryservices;

import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.stocklab.repone.identity.domain.model.valueobjects.StoreAccess;
import pe.stocklab.repone.identity.domain.repositories.MembershipRepository;

/** Resolves the stores a user can work with (TS02, T04). */
@Service
public class StoreQueryService {

  private final MembershipRepository membershipRepository;

  public StoreQueryService(MembershipRepository membershipRepository) {
    this.membershipRepository = membershipRepository;
  }

  @Transactional(readOnly = true)
  public List<StoreAccess> findStoresOfUser(UUID userId) {
    return membershipRepository.findActiveStoreAccessByUserId(userId);
  }
}
