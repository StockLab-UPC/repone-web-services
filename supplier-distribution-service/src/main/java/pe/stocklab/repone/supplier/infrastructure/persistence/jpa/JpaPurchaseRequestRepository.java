package pe.stocklab.repone.supplier.infrastructure.persistence.jpa;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Repository;
import pe.stocklab.repone.supplier.domain.model.aggregates.PurchaseRequest;
import pe.stocklab.repone.supplier.domain.model.valueobjects.PurchaseRequestStatus;
import pe.stocklab.repone.supplier.domain.repositories.PurchaseRequestRepository;

@Repository
class JpaPurchaseRequestRepository implements PurchaseRequestRepository {

  private final SpringDataPurchaseRequestRepository repository;

  JpaPurchaseRequestRepository(SpringDataPurchaseRequestRepository repository) {
    this.repository = repository;
  }

  @Override
  public PurchaseRequest save(PurchaseRequest request) {
    return repository.saveAndFlush(request);
  }

  @Override
  public Optional<PurchaseRequest> findByOrderId(UUID orderId) {
    return repository.findById(orderId);
  }

  @Override
  public Optional<PurchaseRequest> findBySupplierIdAndOrderId(UUID supplierId, UUID orderId) {
    return repository.findBySupplierIdAndOrderId(supplierId, orderId);
  }

  @Override
  public List<PurchaseRequest> findBySupplier(UUID supplierId, PurchaseRequestStatus status) {
    return status == null
        ? repository.findAllBySupplierIdOrderByIssuedAtDesc(supplierId)
        : repository.findAllBySupplierIdAndStatusOrderByIssuedAtDesc(supplierId, status);
  }
}
