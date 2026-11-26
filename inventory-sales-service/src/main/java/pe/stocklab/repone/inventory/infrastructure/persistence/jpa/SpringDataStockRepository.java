package pe.stocklab.repone.inventory.infrastructure.persistence.jpa;

import jakarta.persistence.LockModeType;
import java.util.Collection;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import pe.stocklab.repone.inventory.domain.model.entities.Stock;

interface SpringDataStockRepository extends JpaRepository<Stock, UUID> {

  @Lock(LockModeType.PESSIMISTIC_WRITE)
  @Query("select s from Stock s where s.productId in :productIds order by s.productId")
  List<Stock> lockAllByProductIds(@Param("productIds") Collection<UUID> productIds);
}
