package pe.stocklab.repone.identity.infrastructure.persistence.jpa;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import pe.stocklab.repone.identity.domain.model.entities.SupplierMembership;
import pe.stocklab.repone.identity.domain.model.valueobjects.SupplierAccess;
import pe.stocklab.repone.identity.domain.model.valueobjects.SupplierMembershipId;

interface SpringDataSupplierMembershipRepository
    extends JpaRepository<SupplierMembership, SupplierMembershipId> {

  @Query(
      """
      select new pe.stocklab.repone.identity.domain.model.valueobjects.SupplierAccess(
          m.id.supplierId, m.supplierName, m.role)
      from SupplierMembership m
      where m.id.userId = :userId and m.active = true
      order by m.supplierName
      """)
  List<SupplierAccess> findActiveSupplierAccess(@Param("userId") UUID userId);
}
