package pe.stocklab.repone.replenishment.application.eventhandlers;

import com.fasterxml.jackson.databind.JsonNode;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.springframework.stereotype.Component;
import pe.stocklab.repone.replenishment.application.commandservices.AlertCommandService;
import pe.stocklab.repone.replenishment.domain.model.projections.ProductMetrics;
import pe.stocklab.repone.replenishment.domain.model.projections.TrackedLot;
import pe.stocklab.repone.replenishment.domain.repositories.DailySalesRepository;
import pe.stocklab.repone.replenishment.domain.repositories.OrderRepository;
import pe.stocklab.repone.replenishment.domain.repositories.ProductMetricsRepository;
import pe.stocklab.repone.replenishment.domain.repositories.TrackedLotRepository;
import pe.stocklab.repone.replenishment.domain.services.BusinessCalendar;
import pe.stocklab.repone.shared.events.EventEnvelope;
import pe.stocklab.repone.shared.messaging.IntegrationEventReader;

/**
 * Applies the events of Inventory & Sales to the local projections (Observer through events,
 * Iteration 3). Events can arrive in any order, so unknown products are created as placeholders.
 */
@Component
public class InventoryEventHandler {

  static final String PRODUCT_REGISTERED = "ProductRegistered";
  static final String PRODUCT_SUPPLIER_ASSIGNED = "ProductSupplierAssigned";
  static final String STOCK_CHANGED = "StockChanged";
  static final String SALE_REGISTERED = "SaleRegistered";
  static final String LOT_REGISTERED = "LotRegistered";
  static final String LOT_CHANGED = "LotChanged";
  private static final Set<String> TYPES =
      Set.of(
          PRODUCT_REGISTERED,
          PRODUCT_SUPPLIER_ASSIGNED,
          STOCK_CHANGED,
          SALE_REGISTERED,
          LOT_REGISTERED,
          LOT_CHANGED, "ReceiptApplied");

  private final IntegrationEventReader reader;
  private final ProductMetricsRepository productRepository;
  private final DailySalesRepository dailySalesRepository;
  private final TrackedLotRepository lotRepository;
  private final AlertCommandService alertCommandService;
  private final BusinessCalendar calendar;
  private final OrderRepository orderRepository;

  public InventoryEventHandler(
      IntegrationEventReader reader,
      ProductMetricsRepository productRepository,
      DailySalesRepository dailySalesRepository,
      TrackedLotRepository lotRepository,
      AlertCommandService alertCommandService,
      BusinessCalendar calendar, OrderRepository orderRepository) {
    this.reader = reader;
    this.productRepository = productRepository;
    this.dailySalesRepository = dailySalesRepository;
    this.lotRepository = lotRepository;
    this.alertCommandService = alertCommandService;
    this.calendar = calendar;
    this.orderRepository = orderRepository;
  }

  public boolean supports(String eventType) {
    return TYPES.contains(eventType);
  }

  /** Runs inside the transaction opened by {@link IntegrationEventDispatcher}. */
  public void apply(EventEnvelope<JsonNode> event) {
    switch (event.eventType()) {
      case PRODUCT_REGISTERED -> onProductRegistered(event);
      case PRODUCT_SUPPLIER_ASSIGNED -> onSupplierAssigned(event);
      case STOCK_CHANGED -> onStockChanged(event);
      case SALE_REGISTERED -> onSaleRegistered(event);
      case LOT_REGISTERED, LOT_CHANGED -> onLot(event);
      case "ReceiptApplied" -> onReceiptApplied(event);
      default -> throw new IllegalArgumentException("Unsupported event " + event.eventType());
    }
  }

  private void onReceiptApplied(EventEnvelope<JsonNode> event) {
    ReceiptApplied payload = reader.payload(event, ReceiptApplied.class);
    var order = orderRepository.lockByIdAndStoreId(payload.orderId(), payload.storeId()).orElseThrow();
    if (order.confirmReceipt(payload.receiptId())) orderRepository.save(order);
  }

  record ReceiptApplied(UUID storeId, UUID orderId, UUID receiptId) {}

  private void onProductRegistered(EventEnvelope<JsonNode> event) {
    ProductRegistered payload = reader.payload(event, ProductRegistered.class);
    ProductMetrics product = product(storeOf(payload.storeId(), event), payload.productId());
    product.describe(payload.sku(), payload.name(), payload.price());
    if (payload.supplierId() != null) {
      product.assignSupplier(payload.supplierId());
    }
    boolean becameLow =
        product.updateStock(
            payload.quantity(),
            payload.reorderPoint(),
            payload.quantity() <= payload.reorderPoint());
    productRepository.save(product);
    if (becameLow) {
      alertCommandService.raiseLowStock(product);
    }
  }

  private void onSupplierAssigned(EventEnvelope<JsonNode> event) {
    ProductSupplierAssigned payload = reader.payload(event, ProductSupplierAssigned.class);
    ProductMetrics product = product(storeOf(payload.storeId(), event), payload.productId());
    product.assignSupplier(payload.supplierId());
    productRepository.save(product);
  }

  private void onStockChanged(EventEnvelope<JsonNode> event) {
    StockChanged payload = reader.payload(event, StockChanged.class);
    ProductMetrics product = product(storeOf(payload.storeId(), event), payload.productId());
    boolean becameLow =
        product.updateStock(payload.quantity(), payload.reorderPoint(), payload.lowStock());
    productRepository.save(product);
    if (becameLow) {
      alertCommandService.raiseLowStock(product);
    }
  }

  private void onSaleRegistered(EventEnvelope<JsonNode> event) {
    SaleRegistered payload = reader.payload(event, SaleRegistered.class);
    UUID storeId = storeOf(payload.storeId(), event);
    LocalDate businessDate = calendar.businessDate(payload.soldAt());
    for (SaleRegistered.Line line : payload.lines()) {
      dailySalesRepository.addUnits(storeId, line.productId(), businessDate, line.quantity());
      ProductMetrics product = product(storeId, line.productId());
      product.registerSale(businessDate);
      productRepository.save(product);
    }
  }

  private void onLot(EventEnvelope<JsonNode> event) {
    LotPayload payload = reader.payload(event, LotPayload.class);
    UUID storeId = storeOf(payload.storeId(), event);
    TrackedLot lot =
        lotRepository
            .findById(payload.lotId())
            .orElseGet(() -> new TrackedLot(payload.lotId(), storeId, payload.productId()));
    lot.update(payload.expiresOn(), payload.remainingQuantity());
    lotRepository.save(lot);
    alertCommandService.raiseExpiringIfDue(lot);
  }

  private ProductMetrics product(UUID storeId, UUID productId) {
    return productRepository
        .findById(productId)
        .orElseGet(() -> new ProductMetrics(storeId, productId));
  }

  private static UUID storeOf(UUID payloadStoreId, EventEnvelope<JsonNode> event) {
    return payloadStoreId != null ? payloadStoreId : event.storeId();
  }

  record ProductRegistered(
      UUID storeId,
      UUID productId,
      String sku,
      String name,
      BigDecimal price,
      int quantity,
      int reorderPoint,
      UUID supplierId) {}

  record ProductSupplierAssigned(UUID storeId, UUID productId, UUID supplierId) {}

  record StockChanged(
      UUID storeId, UUID productId, int quantity, int reorderPoint, boolean lowStock) {}

  record SaleRegistered(UUID storeId, Instant soldAt, List<Line> lines) {

    record Line(UUID productId, int quantity) {}
  }

  record LotPayload(
      UUID storeId, UUID productId, UUID lotId, LocalDate expiresOn, int remainingQuantity) {}
}
