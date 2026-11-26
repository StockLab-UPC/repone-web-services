package pe.stocklab.repone.supplier.infrastructure.persistence.jpa;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import pe.stocklab.repone.supplier.domain.model.aggregates.PurchaseRequest;
import pe.stocklab.repone.supplier.domain.model.valueobjects.PurchaseRequestStatus;

interface SpringDataPurchaseRequestRepository extends JpaRepository<PurchaseRequest, UUID> {

  Optional<PurchaseRequest> findBySupplierIdAndOrderId(UUID supplierId, UUID orderId);

  List<PurchaseRequest> findAllBySupplierIdOrderByIssuedAtDesc(UUID supplierId);

  List<PurchaseRequest> findAllBySupplierIdAndStatusOrderByIssuedAtDesc(
      UUID supplierId, PurchaseRequestStatus status);
}
