package pe.stocklab.repone.supplier.infrastructure.persistence.jpa;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import pe.stocklab.repone.supplier.domain.model.entities.StoreDirectoryEntry;

interface SpringDataStoreDirectoryRepository extends JpaRepository<StoreDirectoryEntry, UUID> {}
