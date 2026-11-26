package pe.stocklab.repone.supplier.application.eventhandlers;

import com.fasterxml.jackson.databind.JsonNode;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.stocklab.repone.shared.events.EventEnvelope;
import pe.stocklab.repone.shared.messaging.IntegrationEventReader;
import pe.stocklab.repone.shared.messaging.ProcessedEvents;
import pe.stocklab.repone.supplier.domain.model.aggregates.PurchaseRequest;
import pe.stocklab.repone.supplier.domain.model.aggregates.Supplier;
import pe.stocklab.repone.supplier.domain.model.entities.StoreDirectoryEntry;
import pe.stocklab.repone.supplier.domain.model.entities.SupplierStoreLink;
import pe.stocklab.repone.supplier.domain.model.valueobjects.PurchaseRequestLine;
import pe.stocklab.repone.supplier.domain.repositories.PurchaseRequestRepository;
import pe.stocklab.repone.supplier.domain.repositories.StoreDirectoryRepository;
import pe.stocklab.repone.supplier.domain.repositories.SupplierRepository;
import pe.stocklab.repone.supplier.domain.repositories.SupplierStoreLinkRepository;

/**
 * Applies the events of Identity and Replenishment (Idempotent Consumer). The event id is stored
 * in processed_events in the same transaction as the change, so a repeated delivery does nothing.
 */
@Service
public class DistributionEventHandler {

  private static final Logger log = LoggerFactory.getLogger(DistributionEventHandler.class);

  private final IntegrationEventReader reader;
  private final ProcessedEvents processedEvents;
  private final StoreDirectoryRepository storeDirectoryRepository;
  private final SupplierRepository supplierRepository;
  private final SupplierStoreLinkRepository linkRepository;
  private final PurchaseRequestRepository purchaseRequestRepository;

  public DistributionEventHandler(
      IntegrationEventReader reader,
      ProcessedEvents processedEvents,
      StoreDirectoryRepository storeDirectoryRepository,
      SupplierRepository supplierRepository,
      SupplierStoreLinkRepository linkRepository,
      PurchaseRequestRepository purchaseRequestRepository) {
    this.reader = reader;
    this.processedEvents = processedEvents;
    this.storeDirectoryRepository = storeDirectoryRepository;
    this.supplierRepository = supplierRepository;
    this.linkRepository = linkRepository;
    this.purchaseRequestRepository = purchaseRequestRepository;
  }

  @Transactional
  public void handle(String message) {
    EventEnvelope<JsonNode> event = reader.read(message);
    if (!processedEvents.markProcessed(event.eventId(), event.eventType())) {
      log.debug("Event {} ({}) was already applied", event.eventId(), event.eventType());
      return;
    }
    switch (event.eventType()) {
      case "StoreRegistered" ->
          onStoreRegistered(reader.payload(event, StoreRegisteredPayload.class));
      case "OrderSent" -> onOrderSent(reader.payload(event, OrderSentPayload.class));
      case "OrderCancelled" -> onOrderCancelled(reader.payload(event, OrderCancelledPayload.class));
      default -> log.debug("Event type {} is not used by this service", event.eventType());
    }
  }

  private void onStoreRegistered(StoreRegisteredPayload store) {
    Optional<StoreDirectoryEntry> known = storeDirectoryRepository.findById(store.storeId());
    if (known.isPresent()) {
      known.get().update(store.name(), store.zone());
    } else {
      storeDirectoryRepository.save(
          new StoreDirectoryEntry(store.storeId(), store.name(), store.zone()));
    }
  }

  /**
   * Only a distributor registered on the platform and authorized by the store sees the order
   * (QA03). Orders for suppliers outside the platform travel by WhatsApp and are ignored here.
   */
  private void onOrderSent(OrderSentPayload order) {
    boolean registered =
        supplierRepository.findById(order.supplierId()).map(Supplier::isRegistered).orElse(false);
    boolean authorized =
        linkRepository
            .find(order.supplierId(), order.storeId())
            .map(SupplierStoreLink::isAuthorized)
            .orElse(false);
    if (!registered || !authorized) {
      log.info(
          "Order {} of store {} is not shared with supplier {} (registered={}, authorized={})",
          order.orderId(),
          order.storeId(),
          order.supplierId(),
          registered,
          authorized);
      return;
    }
    if (purchaseRequestRepository.findByOrderId(order.orderId()).isPresent()) {
      return;
    }
    purchaseRequestRepository.save(
        new PurchaseRequest(
            order.orderId(),
            order.supplierId(),
            order.storeId(),
            order.issuedAt(),
            order.total(),
            order.lines().stream()
                .map(
                    line ->
                        new PurchaseRequestLine(
                            line.lineNo(),
                            line.productId(),
                            line.productName(),
                            line.sku(),
                            line.quantity(),
                            line.priceSnapshot()))
                .toList()));
  }

  private void onOrderCancelled(OrderCancelledPayload order) {
    Optional<PurchaseRequest> request = purchaseRequestRepository.findByOrderId(order.orderId());
    if (request.isPresent() && request.get().cancel()) {
      purchaseRequestRepository.save(request.get());
    }
  }
}
