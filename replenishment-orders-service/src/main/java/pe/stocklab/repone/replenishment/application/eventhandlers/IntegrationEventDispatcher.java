package pe.stocklab.repone.replenishment.application.eventhandlers;

import com.fasterxml.jackson.databind.JsonNode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.stocklab.repone.shared.events.EventEnvelope;
import pe.stocklab.repone.shared.messaging.IntegrationEventReader;
import pe.stocklab.repone.shared.messaging.ProcessedEvents;

/**
 * Entry point of the events of the queue replenishment-orders.events. The event id is recorded in
 * processed_events in the same transaction that updates the projections, so a repeated delivery
 * changes nothing (Idempotent Consumer).
 */
@Service
public class IntegrationEventDispatcher {

  private static final Logger log = LoggerFactory.getLogger(IntegrationEventDispatcher.class);

  private final IntegrationEventReader reader;
  private final ProcessedEvents processedEvents;
  private final InventoryEventHandler inventoryEventHandler;
  private final SupplierEventHandler supplierEventHandler;

  public IntegrationEventDispatcher(
      IntegrationEventReader reader,
      ProcessedEvents processedEvents,
      InventoryEventHandler inventoryEventHandler,
      SupplierEventHandler supplierEventHandler) {
    this.reader = reader;
    this.processedEvents = processedEvents;
    this.inventoryEventHandler = inventoryEventHandler;
    this.supplierEventHandler = supplierEventHandler;
  }

  @Transactional
  public void handle(String json) {
    EventEnvelope<JsonNode> event = reader.read(json);
    String type = event.eventType();
    boolean fromInventory = inventoryEventHandler.supports(type);
    if (!fromInventory && !supplierEventHandler.supports(type)) {
      log.debug("Ignoring event {} of type {}", event.eventId(), type);
      return;
    }
    if (!processedEvents.markProcessed(event.eventId(), type)) {
      log.debug("Event {} was already processed", event.eventId());
      return;
    }
    if (fromInventory) {
      inventoryEventHandler.apply(event);
    } else {
      supplierEventHandler.apply(event);
    }
  }
}
