package pe.stocklab.repone.analytics.application.eventhandlers;

import com.fasterxml.jackson.databind.JsonNode;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.stocklab.repone.analytics.domain.repositories.ProjectionRepository;
import pe.stocklab.repone.analytics.domain.services.BusinessCalendar;
import pe.stocklab.repone.shared.events.EventEnvelope;
import pe.stocklab.repone.shared.messaging.IntegrationEventReader;
import pe.stocklab.repone.shared.messaging.ProcessedEvents;

/**
 * Keeps the read model of the rotation panel (CQRS) from the events of Identity, Inventory and
 * Supplier. The event id is stored in processed_events in the same transaction, so a repeated
 * delivery never adds the same sale twice.
 */
@Service
public class RotationEventHandler {

  private static final Logger log = LoggerFactory.getLogger(RotationEventHandler.class);

  private final IntegrationEventReader reader;
  private final ProcessedEvents processedEvents;
  private final ProjectionRepository projection;

  public RotationEventHandler(
      IntegrationEventReader reader,
      ProcessedEvents processedEvents,
      ProjectionRepository projection) {
    this.reader = reader;
    this.processedEvents = processedEvents;
    this.projection = projection;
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
      case "ProductRegistered" ->
          onProductRegistered(reader.payload(event, ProductRegisteredPayload.class));
      case "ProductSupplierAssigned" ->
          onProductSupplierAssigned(reader.payload(event, ProductSupplierAssignedPayload.class));
      case "StockChanged" -> onStockChanged(reader.payload(event, StockChangedPayload.class));
      case "SaleRegistered" -> onSaleRegistered(reader.payload(event, SaleRegisteredPayload.class));
      case "SupplierLinked" -> onSupplierLinked(reader.payload(event, SupplierLinkedPayload.class));
      default -> log.debug("Event type {} is not used by this service", event.eventType());
    }
  }

  private void onStoreRegistered(StoreRegisteredPayload store) {
    projection.saveStore(store.storeId(), store.name(), store.zone());
  }

  private void onProductRegistered(ProductRegisteredPayload product) {
    projection.saveProduct(
        product.storeId(),
        product.productId(),
        product.sku(),
        product.name(),
        product.supplierId(),
        product.quantity(),
        product.reorderPoint());
  }

  private void onProductSupplierAssigned(ProductSupplierAssignedPayload assignment) {
    projection.assignSupplier(
        assignment.storeId(), assignment.productId(), assignment.supplierId());
  }

  private void onStockChanged(StockChangedPayload stock) {
    projection.saveStock(
        stock.storeId(), stock.productId(), stock.quantity(), stock.reorderPoint());
  }

  private void onSaleRegistered(SaleRegisteredPayload sale) {
    LocalDate businessDate = BusinessCalendar.businessDate(sale.soldAt());
    sale.lines()
        .forEach(
            line ->
                projection.addSale(
                    sale.storeId(),
                    line.productId(),
                    businessDate,
                    line.quantity(),
                    line.unitPrice()
                        .multiply(BigDecimal.valueOf(line.quantity()))
                        .setScale(2, RoundingMode.HALF_UP)));
  }

  private void onSupplierLinked(SupplierLinkedPayload link) {
    projection.saveSupplierStore(link.supplierId(), link.storeId(), link.authorized());
  }
}
