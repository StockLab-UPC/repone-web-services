package pe.stocklab.repone.supplier.infrastructure.persistence.jpa;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import pe.stocklab.repone.supplier.domain.model.entities.SupplierStoreLink;
import pe.stocklab.repone.supplier.domain.model.valueobjects.SupplierStoreLinkId;
import pe.stocklab.repone.supplier.domain.model.views.LinkedSupplierView;
import pe.stocklab.repone.supplier.domain.model.views.PortfolioStoreView;

interface SpringDataSupplierStoreLinkRepository
    extends JpaRepository<SupplierStoreLink, SupplierStoreLinkId> {

  @Query(
      """
      select new pe.stocklab.repone.supplier.domain.model.views.LinkedSupplierView(
          s.id, s.name, s.contact, s.phone, s.registered, l.authorized)
      from SupplierStoreLink l join Supplier s on s.id = l.id.supplierId
      where l.id.storeId = :storeId
      order by s.name
      """)
  List<LinkedSupplierView> findSuppliersOfStore(@Param("storeId") UUID storeId);

  @Query(
      """
      select new pe.stocklab.repone.supplier.domain.model.views.PortfolioStoreView(
          l.id.storeId, d.name, d.zone, l.authorizedAt)
      from SupplierStoreLink l left join StoreDirectoryEntry d on d.storeId = l.id.storeId
      where l.id.supplierId = :supplierId and l.authorized = true
      order by d.zone, d.name
      """)
  List<PortfolioStoreView> findAuthorizedStores(@Param("supplierId") UUID supplierId);
}
