package pe.stocklab.repone.inventory.infrastructure.persistence.jpa;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.stocklab.repone.inventory.domain.model.entities.StoreSupplier;
import pe.stocklab.repone.inventory.domain.model.valueobjects.StoreSupplierId;

interface SpringDataStoreSupplierRepository extends JpaRepository<StoreSupplier, StoreSupplierId> {}
