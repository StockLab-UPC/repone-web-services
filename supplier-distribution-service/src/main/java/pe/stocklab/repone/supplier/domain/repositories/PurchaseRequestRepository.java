package pe.stocklab.repone.supplier.domain.repositories;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import pe.stocklab.repone.supplier.domain.model.aggregates.PurchaseRequest;
import pe.stocklab.repone.supplier.domain.model.valueobjects.PurchaseRequestStatus;

public interface PurchaseRequestRepository {

  PurchaseRequest save(PurchaseRequest request);

  Optional<PurchaseRequest> findByOrderId(UUID orderId);

  Optional<PurchaseRequest> findBySupplierIdAndOrderId(UUID supplierId, UUID orderId);

  /** Requests of the supplier, newest first; all of them when status is null. */
  List<PurchaseRequest> findBySupplier(UUID supplierId, PurchaseRequestStatus status);
}
