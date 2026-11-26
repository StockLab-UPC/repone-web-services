package pe.stocklab.repone.supplier.application.queryservices;

import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.stocklab.repone.shared.error.ResourceNotFoundException;
import pe.stocklab.repone.supplier.domain.model.aggregates.Supplier;
import pe.stocklab.repone.supplier.domain.model.views.LinkedSupplierView;
import pe.stocklab.repone.supplier.domain.model.views.PortfolioStoreView;
import pe.stocklab.repone.supplier.domain.repositories.SupplierRepository;
import pe.stocklab.repone.supplier.domain.repositories.SupplierStoreLinkRepository;

/** Suppliers of a store (US12) and profile and portfolio of a distributor (US17, US18). */
@Service
public class SupplierQueryService {

  private final SupplierRepository supplierRepository;
  private final SupplierStoreLinkRepository linkRepository;

  public SupplierQueryService(
      SupplierRepository supplierRepository, SupplierStoreLinkRepository linkRepository) {
    this.supplierRepository = supplierRepository;
    this.linkRepository = linkRepository;
  }

  @Transactional(readOnly = true)
  public List<LinkedSupplierView> suppliersOfStore(UUID storeId) {
    return linkRepository.findSuppliersOfStore(storeId);
  }

  /** Registered distributors the store can still link. */
  @Transactional(readOnly = true)
  public List<Supplier> directory(UUID storeId) {
    return supplierRepository.findRegisteredNotLinkedTo(storeId);
  }

  @Transactional(readOnly = true)
  public Supplier profile(UUID supplierId) {
    return supplierRepository
        .findById(supplierId)
        .orElseThrow(
            () ->
                new ResourceNotFoundException(
                    "SUPPLIER_NOT_FOUND", "No encontramos lo que busca"));
  }

  @Transactional(readOnly = true)
  public List<PortfolioStoreView> portfolio(UUID supplierId) {
    return linkRepository.findAuthorizedStores(supplierId);
  }
}
