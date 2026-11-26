package pe.stocklab.repone.supplier.application.commandservices;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.stocklab.repone.shared.error.ConflictException;
import pe.stocklab.repone.shared.error.ResourceNotFoundException;
import pe.stocklab.repone.shared.events.EventEnvelope;
import pe.stocklab.repone.shared.messaging.OutboxWriter;
import pe.stocklab.repone.supplier.domain.model.aggregates.PurchaseRequest;
import pe.stocklab.repone.supplier.domain.model.events.PurchaseRequestAccepted;
import pe.stocklab.repone.supplier.domain.repositories.PurchaseRequestRepository;

/**
 * US18: the executive accepts an order of a store. PurchaseRequestAccepted goes to the outbox so
 * Replenishment shows the order as accepted. Accepting twice returns the same request.
 */
@Service
public class AcceptPurchaseRequestCommandService {

  private final PurchaseRequestRepository repository;
  private final OutboxWriter outbox;

  public AcceptPurchaseRequestCommandService(
      PurchaseRequestRepository repository, OutboxWriter outbox) {
    this.repository = repository;
    this.outbox = outbox;
  }

  @Transactional
  public PurchaseRequest handle(UUID supplierId, UUID orderId) {
    PurchaseRequest request =
        repository
            .findBySupplierIdAndOrderId(supplierId, orderId)
            .orElseThrow(
                () ->
                    new ResourceNotFoundException(
                        "PURCHASE_REQUEST_NOT_FOUND", "No encontramos ese pedido en su panel"));
    if (request.isCancelled()) {
      throw new ConflictException(
          "PURCHASE_REQUEST_CANCELLED", "La bodega canceló este pedido y ya no se puede aceptar");
    }
    if (request.accept(Instant.now())) {
      List<Object> events = request.pullDomainEvents();
      repository.save(request);
      events.stream()
          .filter(PurchaseRequestAccepted.class::isInstance)
          .forEach(
              event ->
                  outbox.append(
                      request.getOrderId(),
                      EventEnvelope.of(
                          PurchaseRequestAccepted.TYPE, request.getStoreId(), event)));
    }
    return request;
  }
}
