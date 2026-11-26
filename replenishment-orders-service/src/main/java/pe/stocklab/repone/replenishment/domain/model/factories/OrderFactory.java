package pe.stocklab.repone.replenishment.domain.model.factories;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import pe.stocklab.repone.replenishment.domain.model.aggregates.Order;
import pe.stocklab.repone.replenishment.domain.model.valueobjects.DraftOrderLine;
import pe.stocklab.repone.shared.domain.DomainRuleViolationException;

/**
 * Factory pattern (US13): turns the approved list into one draft order per supplier, merging the
 * lines of the same product.
 */
public final class OrderFactory {

  private OrderFactory() {}

  /**
   * @param supplierOf supplier of each product; every product must have one
   * @param supplierName name shown in the order, it may be null when the supplier is unknown yet
   */
  public static List<Order> createPerSupplier(
      UUID storeId,
      List<DraftOrderLine> lines,
      Function<UUID, UUID> supplierOf,
      Function<UUID, String> supplierName) {
    if (lines == null || lines.isEmpty()) {
      throw new DomainRuleViolationException("El pedido debe tener al menos un producto");
    }
    Map<UUID, Map<UUID, DraftOrderLine>> bySupplier = new LinkedHashMap<>();
    for (DraftOrderLine line : lines) {
      if (line.quantity() <= 0) {
        throw new DomainRuleViolationException(
            "Las cantidades del pedido deben ser mayores que cero");
      }
      UUID supplierId = supplierOf.apply(line.productId());
      bySupplier
          .computeIfAbsent(supplierId, id -> new LinkedHashMap<>())
          .merge(
              line.productId(),
              line,
              (current, extra) ->
                  new DraftOrderLine(
                      current.productId(),
                      current.productName(),
                      current.sku(),
                      current.quantity() + extra.quantity(),
                      current.price()));
    }
    List<Order> orders = new ArrayList<>();
    bySupplier.forEach(
        (supplierId, productLines) ->
            orders.add(
                new Order(
                    storeId,
                    supplierId,
                    supplierName.apply(supplierId),
                    List.copyOf(productLines.values()))));
    return orders;
  }
}
