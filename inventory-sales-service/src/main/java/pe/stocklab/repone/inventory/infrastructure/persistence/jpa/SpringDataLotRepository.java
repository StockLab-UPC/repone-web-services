package pe.stocklab.repone.inventory.infrastructure.persistence.jpa;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import pe.stocklab.repone.inventory.domain.model.entities.Lot;
import pe.stocklab.repone.inventory.domain.model.views.LotView;

interface SpringDataLotRepository extends JpaRepository<Lot, UUID> {

  @Query(
      """
      select l from Lot l
      where l.productId in :productIds and l.remainingQuantity > 0
      order by l.productId, l.expiresOn, l.createdAt
      """)
  List<Lot> findAvailable(@Param("productIds") Collection<UUID> productIds);

  @Query(
      "select coalesce(sum(l.remainingQuantity), 0) from Lot l where l.productId = :productId")
  int sumRemaining(@Param("productId") UUID productId);

  @Query(
      """
      select new pe.stocklab.repone.inventory.domain.model.views.LotView(
          l.id, p.id, p.name, l.expiresOn, l.remainingQuantity)
      from Lot l join Product p on p.id = l.productId
      where p.storeId = :storeId and l.remainingQuantity > 0 and l.expiresOn <= :until
      order by l.expiresOn, p.name
      """)
  List<LotView> findExpiring(@Param("storeId") UUID storeId, @Param("until") LocalDate until);
}
