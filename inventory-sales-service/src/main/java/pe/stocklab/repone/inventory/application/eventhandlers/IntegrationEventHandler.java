package pe.stocklab.repone.inventory.application.eventhandlers;

import com.fasterxml.jackson.databind.JsonNode;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.stocklab.repone.inventory.application.commandservices.ApplyReceiptCommand;
import pe.stocklab.repone.inventory.application.commandservices.ApplyReceiptCommandService;
import pe.stocklab.repone.inventory.application.commandservices.LinkStoreSupplierCommandService;
import pe.stocklab.repone.shared.events.EventEnvelope;
import pe.stocklab.repone.shared.messaging.IntegrationEventReader;
import pe.stocklab.repone.shared.messaging.ProcessedEvents;

/**
 * Consumer of the events other contexts publish for Inventory &amp; Sales (queue
 * inventory-sales.events). The event id is recorded in the same transaction as its effect, so a
 * repeated delivery changes nothing (Idempotent Consumer).
 */
@Service
public class IntegrationEventHandler {

  static final String RECEIPT_CONFIRMED = "ReceiptConfirmed";
  static final String SUPPLIER_LINKED = "SupplierLinked";

  private static final Logger log = LoggerFactory.getLogger(IntegrationEventHandler.class);

  private final IntegrationEventReader reader;
  private final ProcessedEvents processedEvents;
  private final ApplyReceiptCommandService applyReceiptCommandService;
  private final LinkStoreSupplierCommandService linkStoreSupplierCommandService;

  public IntegrationEventHandler(
      IntegrationEventReader reader,
      ProcessedEvents processedEvents,
      ApplyReceiptCommandService applyReceiptCommandService,
      LinkStoreSupplierCommandService linkStoreSupplierCommandService) {
    this.reader = reader;
    this.processedEvents = processedEvents;
    this.applyReceiptCommandService = applyReceiptCommandService;
    this.linkStoreSupplierCommandService = linkStoreSupplierCommandService;
  }

  @Transactional
  public void handle(String message) {
    EventEnvelope<JsonNode> event = reader.read(message);
    if (!processedEvents.markProcessed(event.eventId(), event.eventType())) {
      log.debug("Event {} ({}) was already processed", event.eventId(), event.eventType());
      return;
    }
    switch (event.eventType()) {
      case RECEIPT_CONFIRMED -> {
        ReceiptConfirmed receipt = reader.payload(event, ReceiptConfirmed.class);
        applyReceiptCommandService.handle(
            new ApplyReceiptCommand(
                receipt.storeId(),
                receipt.orderId(),
                receipt.receiptId(),
                receipt.lines().stream()
                    .map(line -> new ApplyReceiptCommand.Line(line.productId(), line.quantity()))
                    .toList()));
      }
      case SUPPLIER_LINKED -> {
        SupplierLinked linked = reader.payload(event, SupplierLinked.class);
        linkStoreSupplierCommandService.handle(
            linked.storeId(), linked.supplierId(), linked.name(), linked.registered());
      }
      default -> log.debug("Ignoring event type {}", event.eventType());
    }
  }

  record ReceiptConfirmed(
      UUID storeId, UUID orderId, UUID receiptId, Instant receivedAt, List<Line> lines) {

    record Line(UUID productId, int quantity) {}
  }

  record SupplierLinked(UUID storeId, UUID supplierId, String name, boolean registered) {}
}
