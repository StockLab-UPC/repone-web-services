package pe.stocklab.repone.identity.infrastructure.persistence.jpa;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import pe.stocklab.repone.identity.domain.model.entities.Membership;
import pe.stocklab.repone.identity.domain.model.valueobjects.MembershipId;
import pe.stocklab.repone.identity.domain.model.valueobjects.StoreAccess;

interface SpringDataMembershipRepository extends JpaRepository<Membership, MembershipId> {

  @Query(
      """
      select new pe.stocklab.repone.identity.domain.model.valueobjects.StoreAccess(
          s.id, s.name, s.zone, m.role)
      from Membership m join Store s on s.id = m.id.storeId
      where m.id.userId = :userId and m.active = true
      order by s.name
      """)
  List<StoreAccess> findActiveStoreAccess(@Param("userId") UUID userId);
}
