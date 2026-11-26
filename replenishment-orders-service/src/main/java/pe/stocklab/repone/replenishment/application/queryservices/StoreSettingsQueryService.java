package pe.stocklab.repone.replenishment.application.queryservices;

import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.stocklab.repone.replenishment.domain.model.entities.StoreSettings;
import pe.stocklab.repone.replenishment.domain.repositories.StoreSettingsRepository;

@Service
public class StoreSettingsQueryService {

  private final StoreSettingsRepository settingsRepository;

  public StoreSettingsQueryService(StoreSettingsRepository settingsRepository) {
    this.settingsRepository = settingsRepository;
  }

  /** Stores that never changed their settings use the defaults of the report. */
  @Transactional(readOnly = true)
  public StoreSettings get(UUID storeId) {
    return settingsRepository
        .findByStoreId(storeId)
        .orElseGet(() -> StoreSettings.defaults(storeId));
  }
}
