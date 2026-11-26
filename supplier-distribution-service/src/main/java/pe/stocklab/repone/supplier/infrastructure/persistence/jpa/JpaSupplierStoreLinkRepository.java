package pe.stocklab.repone.supplier.infrastructure.persistence.jpa;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Repository;
import pe.stocklab.repone.supplier.domain.model.entities.SupplierStoreLink;
import pe.stocklab.repone.supplier.domain.model.valueobjects.SupplierStoreLinkId;
import pe.stocklab.repone.supplier.domain.model.views.LinkedSupplierView;
import pe.stocklab.repone.supplier.domain.model.views.PortfolioStoreView;
import pe.stocklab.repone.supplier.domain.repositories.SupplierStoreLinkRepository;

@Repository
class JpaSupplierStoreLinkRepository implements SupplierStoreLinkRepository {

  private final SpringDataSupplierStoreLinkRepository repository;

  JpaSupplierStoreLinkRepository(SpringDataSupplierStoreLinkRepository repository) {
    this.repository = repository;
  }

  @Override
  public SupplierStoreLink save(SupplierStoreLink link) {
    return repository.saveAndFlush(link);
  }

  @Override
  public Optional<SupplierStoreLink> find(UUID supplierId, UUID storeId) {
    return repository.findById(new SupplierStoreLinkId(supplierId, storeId));
  }

  @Override
  public List<LinkedSupplierView> findSuppliersOfStore(UUID storeId) {
    return repository.findSuppliersOfStore(storeId);
  }

  @Override
  public List<PortfolioStoreView> findAuthorizedStores(UUID supplierId) {
    return repository.findAuthorizedStores(supplierId);
  }
}
