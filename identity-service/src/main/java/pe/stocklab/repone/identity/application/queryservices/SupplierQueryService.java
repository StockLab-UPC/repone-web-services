package pe.stocklab.repone.identity.application.queryservices;

import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.stocklab.repone.identity.domain.model.valueobjects.SupplierAccess;
import pe.stocklab.repone.identity.domain.repositories.SupplierMembershipRepository;

/** Resolves the suppliers (distributors) a user works for. */
@Service
public class SupplierQueryService {

  private final SupplierMembershipRepository supplierMembershipRepository;

  public SupplierQueryService(SupplierMembershipRepository supplierMembershipRepository) {
    this.supplierMembershipRepository = supplierMembershipRepository;
  }

  @Transactional(readOnly = true)
  public List<SupplierAccess> findSuppliersOfUser(UUID userId) {
    return supplierMembershipRepository.findActiveSupplierAccessByUserId(userId);
  }
}
