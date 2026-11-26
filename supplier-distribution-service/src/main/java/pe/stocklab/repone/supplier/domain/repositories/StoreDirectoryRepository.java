package pe.stocklab.repone.supplier.domain.repositories;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import pe.stocklab.repone.supplier.domain.model.entities.StoreDirectoryEntry;

public interface StoreDirectoryRepository {

  StoreDirectoryEntry save(StoreDirectoryEntry entry);

  Optional<StoreDirectoryEntry> findById(UUID storeId);

  List<StoreDirectoryEntry> findAllById(Collection<UUID> storeIds);
}
