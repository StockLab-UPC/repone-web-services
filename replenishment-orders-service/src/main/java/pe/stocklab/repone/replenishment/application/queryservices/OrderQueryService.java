package pe.stocklab.repone.replenishment.application.queryservices;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.stocklab.repone.replenishment.domain.model.aggregates.Order;
import pe.stocklab.repone.replenishment.domain.model.projections.StoreSupplier;
import pe.stocklab.repone.replenishment.domain.model.valueobjects.OrderStatus;
import pe.stocklab.repone.replenishment.domain.model.views.OrderDetails;
import pe.stocklab.repone.replenishment.domain.repositories.OrderRepository;
import pe.stocklab.repone.replenishment.domain.repositories.StoreSupplierRepository;
import pe.stocklab.repone.shared.error.ResourceNotFoundException;

/** US15: history and detail of the orders of a store. */
@Service
public class OrderQueryService {

  private final OrderRepository orderRepository;
  private final StoreSupplierRepository supplierRepository;

  public OrderQueryService(
      OrderRepository orderRepository, StoreSupplierRepository supplierRepository) {
    this.orderRepository = orderRepository;
    this.supplierRepository = supplierRepository;
  }

  @Transactional(readOnly = true)
  public List<OrderDetails> list(UUID storeId, OrderStatus status) {
    Map<UUID, StoreSupplier> suppliers = suppliersOf(storeId);
    return orderRepository.findAllByStoreId(storeId, status).stream()
        .map(order -> details(order, suppliers))
        .toList();
  }

  @Transactional(readOnly = true)
  public OrderDetails get(UUID storeId, UUID orderId) {
    Order order =
        orderRepository
            .findByIdAndStoreId(orderId, storeId)
            .orElseThrow(
                () -> new ResourceNotFoundException("ORDER_NOT_FOUND", "No encontramos el pedido"));
    return details(order, suppliersOf(storeId));
  }

  private Map<UUID, StoreSupplier> suppliersOf(UUID storeId) {
    return supplierRepository.findAllByStoreId(storeId).stream()
        .collect(Collectors.toMap(StoreSupplier::getSupplierId, Function.identity()));
  }

  private static OrderDetails details(Order order, Map<UUID, StoreSupplier> suppliers) {
    return OrderDetails.of(order, suppliers.get(order.getSupplierId()));
  }
}
