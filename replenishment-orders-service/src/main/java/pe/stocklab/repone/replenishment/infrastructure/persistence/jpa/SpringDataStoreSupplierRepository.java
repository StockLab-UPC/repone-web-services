package pe.stocklab.repone.replenishment.infrastructure.persistence.jpa;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import pe.stocklab.repone.replenishment.domain.model.projections.StoreSupplier;
import pe.stocklab.repone.replenishment.domain.model.projections.StoreSupplierId;

interface SpringDataStoreSupplierRepository extends JpaRepository<StoreSupplier, StoreSupplierId> {

  List<StoreSupplier> findAllByIdStoreId(UUID storeId);
}
