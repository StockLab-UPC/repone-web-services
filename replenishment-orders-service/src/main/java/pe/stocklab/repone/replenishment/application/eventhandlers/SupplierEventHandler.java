package pe.stocklab.repone.replenishment.application.eventhandlers;

import com.fasterxml.jackson.databind.JsonNode;
import java.time.Instant;
import java.util.Set;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import pe.stocklab.repone.replenishment.domain.model.projections.StoreSupplier;
import pe.stocklab.repone.replenishment.domain.repositories.OrderRepository;
import pe.stocklab.repone.replenishment.domain.repositories.StoreSupplierRepository;
import pe.stocklab.repone.shared.events.EventEnvelope;
import pe.stocklab.repone.shared.messaging.IntegrationEventReader;

/** Applies the events of Supplier & Distribution: linked suppliers and accepted orders. */
@Component
public class SupplierEventHandler {

  static final String SUPPLIER_LINKED = "SupplierLinked";
  static final String PURCHASE_REQUEST_ACCEPTED = "PurchaseRequestAccepted";
  private static final Set<String> TYPES = Set.of(SUPPLIER_LINKED, PURCHASE_REQUEST_ACCEPTED);
  private static final Logger log = LoggerFactory.getLogger(SupplierEventHandler.class);

  private final IntegrationEventReader reader;
  private final StoreSupplierRepository supplierRepository;
  private final OrderRepository orderRepository;

  public SupplierEventHandler(
      IntegrationEventReader reader,
      StoreSupplierRepository supplierRepository,
      OrderRepository orderRepository) {
    this.reader = reader;
    this.supplierRepository = supplierRepository;
    this.orderRepository = orderRepository;
  }

  public boolean supports(String eventType) {
    return TYPES.contains(eventType);
  }

  /** Runs inside the transaction opened by {@link IntegrationEventDispatcher}. */
  public void apply(EventEnvelope<JsonNode> event) {
    switch (event.eventType()) {
      case SUPPLIER_LINKED -> onSupplierLinked(event);
      case PURCHASE_REQUEST_ACCEPTED -> onPurchaseRequestAccepted(event);
      default -> throw new IllegalArgumentException("Unsupported event " + event.eventType());
    }
  }

  private void onSupplierLinked(EventEnvelope<JsonNode> event) {
    SupplierLinked payload = reader.payload(event, SupplierLinked.class);
    UUID storeId = payload.storeId() != null ? payload.storeId() : event.storeId();
    StoreSupplier supplier =
        supplierRepository
            .find(storeId, payload.supplierId())
            .orElseGet(() -> new StoreSupplier(storeId, payload.supplierId()));
    supplier.update(
        payload.name(),
        payload.contact(),
        payload.phone(),
        payload.registered(),
        payload.authorized());
    supplierRepository.save(supplier);
  }

  /** US18: the store sees that the distributor accepted its order. */
  private void onPurchaseRequestAccepted(EventEnvelope<JsonNode> event) {
    PurchaseRequestAccepted payload = reader.payload(event, PurchaseRequestAccepted.class);
    UUID storeId = payload.storeId() != null ? payload.storeId() : event.storeId();
    orderRepository
        .findByIdAndStoreId(payload.orderId(), storeId)
        .ifPresentOrElse(
            order -> {
              Instant acceptedAt =
                  payload.acceptedAt() == null ? event.occurredAt() : payload.acceptedAt();
              if (order.accept(acceptedAt)) {
                orderRepository.save(order);
              }
            },
            () -> log.warn("Accepted order {} is unknown in store {}", payload.orderId(), storeId));
  }

  record SupplierLinked(
      UUID storeId,
      UUID supplierId,
      String name,
      String contact,
      String phone,
      boolean registered,
      boolean authorized) {}

  record PurchaseRequestAccepted(
      UUID storeId, UUID orderId, UUID supplierId, Instant acceptedAt) {}
}
