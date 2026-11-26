package pe.stocklab.repone.identity.infrastructure.persistence.jpa;

import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Repository;
import pe.stocklab.repone.identity.domain.model.valueobjects.StoreAccess;
import pe.stocklab.repone.identity.domain.repositories.MembershipRepository;

@Repository
class JpaMembershipRepository implements MembershipRepository {

  private final SpringDataMembershipRepository repository;

  JpaMembershipRepository(SpringDataMembershipRepository repository) {
    this.repository = repository;
  }

  @Override
  public List<StoreAccess> findActiveStoreAccessByUserId(UUID userId) {
    return repository.findActiveStoreAccess(userId);
  }
}
