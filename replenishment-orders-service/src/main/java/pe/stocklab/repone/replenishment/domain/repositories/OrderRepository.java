package pe.stocklab.repone.replenishment.domain.repositories;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import pe.stocklab.repone.replenishment.domain.model.aggregates.Order;
import pe.stocklab.repone.replenishment.domain.model.valueobjects.OrderStatus;

public interface OrderRepository {

  Order save(Order order);

  Optional<Order> findByIdAndStoreId(UUID orderId, UUID storeId);

  /** Locks the order for update, so two receipts of the same order are applied one after other. */
  Optional<Order> lockByIdAndStoreId(UUID orderId, UUID storeId);

  /** Newest first; a null status returns every order. */
  List<Order> findAllByStoreId(UUID storeId, OrderStatus status);

  /** Units ordered and not received yet, per product, of the orders already issued. */
  Map<UUID, Integer> pendingUnitsByProduct(UUID storeId);

  /** Order that already has a receipt with this id, if any. */
  Optional<UUID> findOrderIdOfReceipt(UUID receiptId);
}
