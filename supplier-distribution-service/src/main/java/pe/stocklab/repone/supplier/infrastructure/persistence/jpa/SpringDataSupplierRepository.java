package pe.stocklab.repone.supplier.infrastructure.persistence.jpa;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import pe.stocklab.repone.supplier.domain.model.aggregates.Supplier;

interface SpringDataSupplierRepository extends JpaRepository<Supplier, UUID> {

  @Query(
      """
      select s from Supplier s
      where s.registered = true
        and not exists (
          select 1 from SupplierStoreLink l
          where l.id.supplierId = s.id and l.id.storeId = :storeId)
      order by s.name
      """)
  List<Supplier> findRegisteredNotLinkedTo(@Param("storeId") UUID storeId);

  @Query(
      """
      select count(s) > 0 from Supplier s join SupplierStoreLink l on l.id.supplierId = s.id
      where l.id.storeId = :storeId and lower(s.name) = :name
      """)
  boolean existsLinkedWithName(@Param("storeId") UUID storeId, @Param("name") String name);
}
