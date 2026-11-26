package pe.stocklab.repone.replenishment.application.commandservices;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.stocklab.repone.replenishment.application.errors.UnprocessableEntityException;
import pe.stocklab.repone.replenishment.domain.exceptions.InvalidOrderOperationException;
import pe.stocklab.repone.replenishment.domain.model.aggregates.Order;
import pe.stocklab.repone.replenishment.domain.model.entities.OrderLine;
import pe.stocklab.repone.replenishment.domain.model.events.OrderCancelled;
import pe.stocklab.repone.replenishment.domain.model.events.OrderSent;
import pe.stocklab.repone.replenishment.domain.model.events.ReceiptConfirmed;
import pe.stocklab.repone.replenishment.domain.model.factories.OrderFactory;
import pe.stocklab.repone.replenishment.domain.model.projections.ProductMetrics;
import pe.stocklab.repone.replenishment.domain.model.projections.StoreSupplier;
import pe.stocklab.repone.replenishment.domain.model.valueobjects.DraftOrderLine;
import pe.stocklab.repone.replenishment.domain.model.views.OrderDetails;
import pe.stocklab.repone.replenishment.domain.repositories.OrderRepository;
import pe.stocklab.repone.replenishment.domain.repositories.ProductMetricsRepository;
import pe.stocklab.repone.replenishment.domain.repositories.StoreSupplierRepository;
import pe.stocklab.repone.replenishment.domain.repositories.SuggestionAdjustmentRepository;
import pe.stocklab.repone.replenishment.domain.services.BusinessCalendar;
import pe.stocklab.repone.shared.error.ConflictException;
import pe.stocklab.repone.shared.error.ResourceNotFoundException;
import pe.stocklab.repone.shared.events.EventEnvelope;
import pe.stocklab.repone.shared.messaging.OutboxWriter;

/**
 * Life cycle of the purchase orders (US13 to US16). Every change and its events are saved in one
 * transaction; the outbox publisher sends the events to RabbitMQ afterwards.
 */
@Service
public class OrderCommandService {

  private final OrderRepository orderRepository;
  private final ProductMetricsRepository productRepository;
  private final StoreSupplierRepository supplierRepository;
  private final SuggestionAdjustmentRepository adjustmentRepository;
  private final OutboxWriter outbox;
  private final BusinessCalendar calendar;

  public OrderCommandService(
      OrderRepository orderRepository,
      ProductMetricsRepository productRepository,
      StoreSupplierRepository supplierRepository,
      SuggestionAdjustmentRepository adjustmentRepository,
      OutboxWriter outbox,
      BusinessCalendar calendar) {
    this.orderRepository = orderRepository;
    this.productRepository = productRepository;
    this.supplierRepository = supplierRepository;
    this.adjustmentRepository = adjustmentRepository;
    this.outbox = outbox;
    this.calendar = calendar;
  }

  /** US13: one draft order per supplier with the approved quantities. */
  @Transactional
  public List<OrderDetails> generate(GenerateOrdersCommand command) {
    List<UUID> productIds =
        command.lines().stream().map(GenerateOrdersCommand.Line::productId).distinct().toList();
    Map<UUID, ProductMetrics> products =
        productRepository.findAllByStoreIdAndIdIn(command.storeId(), productIds).stream()
            .collect(Collectors.toMap(ProductMetrics::getProductId, Function.identity()));
    if (products.size() != productIds.size()) {
      throw new ResourceNotFoundException(
          "PRODUCT_NOT_FOUND", "Uno de los productos del pedido no existe en su local");
    }
    List<String> withoutSupplier =
        productIds.stream()
            .map(products::get)
            .filter(product -> product.getSupplierId() == null)
            .map(ProductMetrics::displayName)
            .toList();
    if (!withoutSupplier.isEmpty()) {
      throw new UnprocessableEntityException(
          "PRODUCTS_WITHOUT_SUPPLIER",
          "Asigne un proveedor a: " + String.join(", ", withoutSupplier));
    }
    Map<UUID, StoreSupplier> suppliers = suppliersOf(command.storeId());
    List<DraftOrderLine> drafts =
        command.lines().stream()
            .map(
                line -> {
                  ProductMetrics product = products.get(line.productId());
                  return new DraftOrderLine(
                      product.getProductId(),
                      product.displayName(),
                      product.getSku(),
                      line.quantity(),
                      product.getPrice());
                })
            .toList();
    List<Order> orders =
        OrderFactory.createPerSupplier(
            command.storeId(),
            drafts,
            productId -> products.get(productId).getSupplierId(),
            supplierId ->
                Optional.ofNullable(suppliers.get(supplierId))
                    .map(StoreSupplier::getName)
                    .orElse(null));
    orders.forEach(orderRepository::save);
    // The approved quantities are now in the orders: the adjustments are done.
    adjustmentRepository
        .findActive(command.storeId(), productIds)
        .forEach(adjustment -> adjustment.clear(calendar.now()));
    return orders.stream().map(order -> details(order, suppliers)).toList();
  }

  /** US14: issues the order through the platform or prepares the WhatsApp message. */
  @Transactional
  public SendOrderResult send(UUID storeId, UUID orderId) {
    Order order = load(storeId, orderId);
    Optional<StoreSupplier> supplier = supplierRepository.find(storeId, order.getSupplierId());
    boolean viaPlatform = supplier.map(StoreSupplier::receivesOrdersOnPlatform).orElse(false);
    try {
      order.send(calendar.now(), viaPlatform);
    } catch (InvalidOrderOperationException e) {
      throw new ConflictException(e.getCode(), e.getMessage());
    }
    orderRepository.save(order);
    appendEvents(order);
    OrderDetails details = details(order, suppliersOf(storeId));
    String supplierName = details.supplierName() == null ? "su proveedor" : details.supplierName();
    if (viaPlatform) {
      return new SendOrderResult(
          details,
          SendOrderResult.PLATFORM,
          null,
          "Pedido enviado a " + supplierName + ". Lo verá en su panel de Repone.");
    }
    String text = whatsappText(order, supplierName);
    String phone =
        supplier.map(StoreSupplier::getPhone).map(OrderCommandService::digits).orElse("");
    String url =
        "https://wa.me/"
            + phone
            + "?text="
            + URLEncoder.encode(text, StandardCharsets.UTF_8).replace("+", "%20");
    return new SendOrderResult(details, SendOrderResult.WHATSAPP, url, text);
  }

  /** US16: applies a receipt exactly once per receiptId. */
  @Transactional
  public ReceiptResult receive(ReceiveOrderCommand command) {
    Optional<UUID> orderOfReceipt = orderRepository.findOrderIdOfReceipt(command.receiptId());
    if (orderOfReceipt.isPresent()) {
      if (!orderOfReceipt.get().equals(command.orderId())) {
        throw new ConflictException(
            "RECEIPT_ID_IN_USE", "Ese código de recepción ya se usó en otro pedido");
      }
      return new ReceiptResult(
          details(load(command.storeId(), command.orderId()), suppliersOf(command.storeId())),
          true);
    }
    Order order =
        orderRepository
            .lockByIdAndStoreId(command.orderId(), command.storeId())
            .orElseThrow(OrderCommandService::orderNotFound);
    if (order.findReceipt(command.receiptId()).isPresent()) {
      return new ReceiptResult(details(order, suppliersOf(command.storeId())), true);
    }
    try {
      order.receive(command.receiptId(), command.unitsByProduct(), calendar.now());
    } catch (InvalidOrderOperationException e) {
      throw new ConflictException(e.getCode(), e.getMessage());
    }
    orderRepository.save(order);
    appendEvents(order);
    return new ReceiptResult(details(order, suppliersOf(command.storeId())), false);
  }

  @Transactional
  public OrderDetails cancel(UUID storeId, UUID orderId) {
    Order order = load(storeId, orderId);
    try {
      order.cancel(calendar.now());
    } catch (InvalidOrderOperationException e) {
      throw new ConflictException(e.getCode(), e.getMessage());
    }
    orderRepository.save(order);
    appendEvents(order);
    return details(order, suppliersOf(storeId));
  }

  private void appendEvents(Order order) {
    for (Object event : order.pullDomainEvents()) {
      String type =
          switch (event) {
            case OrderSent sent -> OrderSent.TYPE;
            case ReceiptConfirmed receipt -> ReceiptConfirmed.TYPE;
            case OrderCancelled cancelled -> OrderCancelled.TYPE;
            default -> throw new IllegalStateException("Unknown event " + event);
          };
      outbox.append(order.getId(), EventEnvelope.of(type, order.getStoreId(), event));
    }
  }

  private Order load(UUID storeId, UUID orderId) {
    return orderRepository
        .findByIdAndStoreId(orderId, storeId)
        .orElseThrow(OrderCommandService::orderNotFound);
  }

  private Map<UUID, StoreSupplier> suppliersOf(UUID storeId) {
    return supplierRepository.findAllByStoreId(storeId).stream()
        .collect(Collectors.toMap(StoreSupplier::getSupplierId, Function.identity()));
  }

  private static OrderDetails details(Order order, Map<UUID, StoreSupplier> suppliers) {
    return OrderDetails.of(order, suppliers.get(order.getSupplierId()));
  }

  private static String whatsappText(Order order, String supplierName) {
    StringBuilder text =
        new StringBuilder("Hola ")
            .append(supplierName)
            .append(", le envío un pedido desde Repone:");
    for (OrderLine line : order.getLines()) {
      text.append("\n- ").append(line.getQuantity()).append(" x ").append(line.getProductName());
    }
    return text.append("\nTotal referencial: S/ ")
        .append(order.total().toPlainString())
        .append("\nGracias.")
        .toString();
  }

  private static String digits(String phone) {
    return phone.replaceAll("\\D", "");
  }

  private static ResourceNotFoundException orderNotFound() {
    return new ResourceNotFoundException("ORDER_NOT_FOUND", "No encontramos el pedido");
  }
}
