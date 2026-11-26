package pe.stocklab.repone.identity.infrastructure.persistence.jpa;

import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Repository;
import pe.stocklab.repone.identity.domain.model.valueobjects.SupplierAccess;
import pe.stocklab.repone.identity.domain.repositories.SupplierMembershipRepository;

@Repository
class JpaSupplierMembershipRepository implements SupplierMembershipRepository {

  private final SpringDataSupplierMembershipRepository repository;

  JpaSupplierMembershipRepository(SpringDataSupplierMembershipRepository repository) {
    this.repository = repository;
  }

  @Override
  public List<SupplierAccess> findActiveSupplierAccessByUserId(UUID userId) {
    return repository.findActiveSupplierAccess(userId);
  }
}
