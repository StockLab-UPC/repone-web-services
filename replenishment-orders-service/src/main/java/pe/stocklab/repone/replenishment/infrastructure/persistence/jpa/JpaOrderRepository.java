package pe.stocklab.repone.replenishment.infrastructure.persistence.jpa;

import jakarta.persistence.EntityManager;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Repository;
import pe.stocklab.repone.replenishment.domain.model.aggregates.Order;
import pe.stocklab.repone.replenishment.domain.model.valueobjects.OrderStatus;
import pe.stocklab.repone.replenishment.domain.repositories.OrderRepository;

@Repository
class JpaOrderRepository implements OrderRepository {

  /** Orders already issued whose units count as pending for the suggestions. */
  private static final List<OrderStatus> OPEN =
      List.of(OrderStatus.SENT, OrderStatus.ACCEPTED, OrderStatus.PARTIALLY_RECEIVED);

  private final SpringDataOrderRepository repository;
  private final EntityManager entityManager;

  JpaOrderRepository(SpringDataOrderRepository repository, EntityManager entityManager) {
    this.repository = repository;
    this.entityManager = entityManager;
  }

  /** A loaded order is saved by dirty checking, so new receipts are persisted, not merged. */
  @Override
  public Order save(Order order) {
    return entityManager.contains(order) ? order : repository.save(order);
  }

  @Override
  public Optional<Order> findByIdAndStoreId(UUID orderId, UUID storeId) {
    return repository.findByIdAndStoreId(orderId, storeId);
  }

  @Override
  public Optional<Order> lockByIdAndStoreId(UUID orderId, UUID storeId) {
    return repository.lockByIdAndStoreId(orderId, storeId);
  }

  @Override
  public List<Order> findAllByStoreId(UUID storeId, OrderStatus status) {
    return status == null
        ? repository.findAllByStoreIdOrderByCreatedAtDesc(storeId)
        : repository.findAllByStoreIdAndStatusOrderByCreatedAtDesc(storeId, status);
  }

  @Override
  public Map<UUID, Integer> pendingUnitsByProduct(UUID storeId) {
    Map<UUID, Integer> pending = new HashMap<>();
    for (Object[] row : repository.sumPendingUnits(storeId, OPEN)) {
      pending.put((UUID) row[0], ((Number) row[1]).intValue());
    }
    return pending;
  }

  @Override
  public Optional<UUID> findOrderIdOfReceipt(UUID receiptId) {
    return repository.findOrderIdOfReceipt(receiptId);
  }
}
