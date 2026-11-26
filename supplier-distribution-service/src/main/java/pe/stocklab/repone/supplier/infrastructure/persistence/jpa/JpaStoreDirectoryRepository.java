package pe.stocklab.repone.supplier.infrastructure.persistence.jpa;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Repository;
import pe.stocklab.repone.supplier.domain.model.entities.StoreDirectoryEntry;
import pe.stocklab.repone.supplier.domain.repositories.StoreDirectoryRepository;

@Repository
class JpaStoreDirectoryRepository implements StoreDirectoryRepository {

  private final SpringDataStoreDirectoryRepository repository;

  JpaStoreDirectoryRepository(SpringDataStoreDirectoryRepository repository) {
    this.repository = repository;
  }

  @Override
  public StoreDirectoryEntry save(StoreDirectoryEntry entry) {
    return repository.save(entry);
  }

  @Override
  public Optional<StoreDirectoryEntry> findById(UUID storeId) {
    return repository.findById(storeId);
  }

  @Override
  public List<StoreDirectoryEntry> findAllById(Collection<UUID> storeIds) {
    return repository.findAllById(storeIds);
  }
}
