package pe.stocklab.repone.replenishment.domain.repositories;

import java.util.Optional;
import java.util.UUID;
import pe.stocklab.repone.replenishment.domain.model.entities.StoreSettings;

public interface StoreSettingsRepository {

  Optional<StoreSettings> findByStoreId(UUID storeId);

  StoreSettings save(StoreSettings settings);
}
