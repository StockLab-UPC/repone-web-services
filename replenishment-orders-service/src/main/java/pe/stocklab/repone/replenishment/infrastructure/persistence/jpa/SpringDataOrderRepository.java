package pe.stocklab.repone.replenishment.infrastructure.persistence.jpa;

import jakarta.persistence.LockModeType;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import pe.stocklab.repone.replenishment.domain.model.aggregates.Order;
import pe.stocklab.repone.replenishment.domain.model.valueobjects.OrderStatus;

interface SpringDataOrderRepository extends JpaRepository<Order, UUID> {

  Optional<Order> findByIdAndStoreId(UUID id, UUID storeId);

  @Lock(LockModeType.PESSIMISTIC_WRITE)
  @Query("select o from PurchaseOrder o where o.id = :id and o.storeId = :storeId")
  Optional<Order> lockByIdAndStoreId(@Param("id") UUID id, @Param("storeId") UUID storeId);

  List<Order> findAllByStoreIdOrderByCreatedAtDesc(UUID storeId);

  List<Order> findAllByStoreIdAndStatusOrderByCreatedAtDesc(UUID storeId, OrderStatus status);

  @Query(
      "select l.productId, sum(l.quantity - l.receivedQuantity) from OrderLine l"
          + " where l.order.storeId = :storeId and l.order.status in :statuses"
          + " group by l.productId")
  List<Object[]> sumPendingUnits(
      @Param("storeId") UUID storeId, @Param("statuses") Collection<OrderStatus> statuses);

  @Query("select r.order.id from Receipt r where r.id = :receiptId")
  Optional<UUID> findOrderIdOfReceipt(@Param("receiptId") UUID receiptId);
}
