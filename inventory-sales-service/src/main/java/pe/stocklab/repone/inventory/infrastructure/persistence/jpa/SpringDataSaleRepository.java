package pe.stocklab.repone.inventory.infrastructure.persistence.jpa;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import pe.stocklab.repone.inventory.domain.model.aggregates.Sale;

interface SpringDataSaleRepository extends JpaRepository<Sale, UUID> {

  Optional<Sale> findByStoreIdAndClientSaleId(UUID storeId, UUID clientSaleId);

  @Query(
      value =
          """
          select count(distinct s.id) as salesCount,
                 coalesce(sum(l.quantity), 0) as unitsSold,
                 coalesce(sum(l.quantity * l.unit_price), 0) as total
          from sales s join sale_lines l on l.sale_id = s.id
          where s.store_id = :storeId and s.sold_at >= :from and s.sold_at < :to
          """,
      nativeQuery = true)
  SummaryRow summarize(
      @Param("storeId") UUID storeId, @Param("from") Instant from, @Param("to") Instant to);

  interface SummaryRow {
    long getSalesCount();

    long getUnitsSold();

    BigDecimal getTotal();
  }
}
