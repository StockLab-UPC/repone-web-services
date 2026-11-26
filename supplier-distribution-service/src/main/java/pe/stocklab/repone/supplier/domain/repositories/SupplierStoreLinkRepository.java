package pe.stocklab.repone.supplier.domain.repositories;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import pe.stocklab.repone.supplier.domain.model.entities.SupplierStoreLink;
import pe.stocklab.repone.supplier.domain.model.views.LinkedSupplierView;
import pe.stocklab.repone.supplier.domain.model.views.PortfolioStoreView;

public interface SupplierStoreLinkRepository {

  SupplierStoreLink save(SupplierStoreLink link);

  Optional<SupplierStoreLink> find(UUID supplierId, UUID storeId);

  List<LinkedSupplierView> findSuppliersOfStore(UUID storeId);

  List<PortfolioStoreView> findAuthorizedStores(UUID supplierId);
}
