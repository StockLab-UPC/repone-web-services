package pe.stocklab.repone.supplier.application.queryservices;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.stocklab.repone.supplier.domain.model.aggregates.PurchaseRequest;
import pe.stocklab.repone.supplier.domain.model.entities.StoreDirectoryEntry;
import pe.stocklab.repone.supplier.domain.model.valueobjects.PurchaseRequestStatus;
import pe.stocklab.repone.supplier.domain.repositories.PurchaseRequestRepository;
import pe.stocklab.repone.supplier.domain.repositories.StoreDirectoryRepository;

/** US18: orders that the stores of the portfolio sent to the distributor. */
@Service
public class PurchaseRequestQueryService {

  private final PurchaseRequestRepository purchaseRequestRepository;
  private final StoreDirectoryRepository storeDirectoryRepository;

  public PurchaseRequestQueryService(
      PurchaseRequestRepository purchaseRequestRepository,
      StoreDirectoryRepository storeDirectoryRepository) {
    this.purchaseRequestRepository = purchaseRequestRepository;
    this.storeDirectoryRepository = storeDirectoryRepository;
  }

  @Transactional(readOnly = true)
  public List<PurchaseRequestDetails> list(UUID supplierId, PurchaseRequestStatus status) {
    List<PurchaseRequest> requests = purchaseRequestRepository.findBySupplier(supplierId, status);
    Map<UUID, StoreDirectoryEntry> stores =
        storeDirectoryRepository
            .findAllById(requests.stream().map(PurchaseRequest::getStoreId).distinct().toList())
            .stream()
            .collect(Collectors.toMap(StoreDirectoryEntry::getStoreId, Function.identity()));
    return requests.stream()
        .map(request -> describe(request, stores.get(request.getStoreId())))
        .toList();
  }

  @Transactional(readOnly = true)
  public PurchaseRequestDetails describe(PurchaseRequest request) {
    return describe(request, storeDirectoryRepository.findById(request.getStoreId()).orElse(null));
  }

  private static PurchaseRequestDetails describe(
      PurchaseRequest request, StoreDirectoryEntry store) {
    return store == null
        ? new PurchaseRequestDetails(request, null, null)
        : new PurchaseRequestDetails(request, store.getName(), store.getZone());
  }
}
