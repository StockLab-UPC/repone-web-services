package pe.stocklab.repone.replenishment.interfaces.rest.transform;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import pe.stocklab.repone.replenishment.application.commandservices.GenerateOrdersCommand;
import pe.stocklab.repone.replenishment.application.commandservices.ReceiveOrderCommand;
import pe.stocklab.repone.replenishment.application.commandservices.SendOrderResult;
import pe.stocklab.repone.replenishment.domain.model.aggregates.Order;
import pe.stocklab.repone.replenishment.domain.model.views.OrderDetails;
import pe.stocklab.repone.replenishment.interfaces.rest.resources.GenerateOrdersResource;
import pe.stocklab.repone.replenishment.interfaces.rest.resources.OrderLineResource;
import pe.stocklab.repone.replenishment.interfaces.rest.resources.OrderResource;
import pe.stocklab.repone.replenishment.interfaces.rest.resources.OrderSummaryResource;
import pe.stocklab.repone.replenishment.interfaces.rest.resources.ReceiptResource;
import pe.stocklab.repone.replenishment.interfaces.rest.resources.ReceiveOrderResource;
import pe.stocklab.repone.replenishment.interfaces.rest.resources.SendOrderResultResource;

public final class OrderResourceAssembler {

  private OrderResourceAssembler() {}

  public static GenerateOrdersCommand toCommand(UUID storeId, GenerateOrdersResource resource) {
    return new GenerateOrdersCommand(
        storeId,
        resource.lines().stream()
            .map(line -> new GenerateOrdersCommand.Line(line.productId(), line.quantity()))
            .toList());
  }

  /** Lines of the same product are added up. */
  public static ReceiveOrderCommand toCommand(
      UUID storeId, UUID orderId, ReceiveOrderResource resource) {
    Map<UUID, Integer> units = new LinkedHashMap<>();
    resource.lines().forEach(line -> units.merge(line.productId(), line.quantity(), Integer::sum));
    return new ReceiveOrderCommand(storeId, orderId, resource.receiptId(), units);
  }

  public static OrderSummaryResource toSummary(OrderDetails details) {
    Order order = details.order();
    return new OrderSummaryResource(
        order.getId(),
        order.getSupplierId(),
        details.supplierName(),
        order.getStatus().name(),
        order.getCreatedAt(),
        order.getIssuedAt(),
        order.getAcceptedAt(),
        order.total(),
        order.getLines().size());
  }

  public static OrderResource toResource(OrderDetails details) {
    Order order = details.order();
    return new OrderResource(
        order.getId(),
        order.getSupplierId(),
        details.supplierName(),
        details.supplierRegistered(),
        order.getStatus().name(),
        order.getCreatedAt(),
        order.getIssuedAt(),
        order.getAcceptedAt(),
        order.total(),
        order.getLines().stream()
            .map(
                line ->
                    new OrderLineResource(
                        line.getLineNo(),
                        line.getProductId(),
                        line.getProductName(),
                        line.getSku(),
                        line.getQuantity(),
                        line.getReceivedQuantity(),
                        line.pendingQuantity(),
                        line.getPriceSnapshot()))
            .toList(),
        order.getReceipts().stream()
            .map(
                receipt ->
                    new ReceiptResource(
                        receipt.getId(),
                        receipt.getReceivedAt(),
                        receipt.getStatus(),
                        receipt.getLines().stream()
                            .map(
                                line ->
                                    new ReceiptResource.Line(line.productId(), line.quantity()))
                            .toList()))
            .toList());
  }

  public static SendOrderResultResource toResource(SendOrderResult result) {
    return new SendOrderResultResource(
        toResource(result.order()), result.channel(), result.whatsappUrl(), result.message());
  }
}
