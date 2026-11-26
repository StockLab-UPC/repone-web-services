package pe.stocklab.repone.replenishment.infrastructure.persistence.jpa;

import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Repository;
import pe.stocklab.repone.replenishment.domain.model.entities.StoreSettings;
import pe.stocklab.repone.replenishment.domain.repositories.StoreSettingsRepository;

@Repository
class JpaStoreSettingsRepository implements StoreSettingsRepository {

  private final SpringDataStoreSettingsRepository repository;

  JpaStoreSettingsRepository(SpringDataStoreSettingsRepository repository) {
    this.repository = repository;
  }

  @Override
  public Optional<StoreSettings> findByStoreId(UUID storeId) {
    return repository.findById(storeId);
  }

  @Override
  public StoreSettings save(StoreSettings settings) {
    return repository.save(settings);
  }
}
