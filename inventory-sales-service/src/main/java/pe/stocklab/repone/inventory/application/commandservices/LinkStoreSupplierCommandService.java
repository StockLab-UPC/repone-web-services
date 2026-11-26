package pe.stocklab.repone.inventory.application.commandservices;

import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.stocklab.repone.inventory.domain.model.entities.StoreSupplier;
import pe.stocklab.repone.inventory.domain.model.valueobjects.StoreSupplierId;
import pe.stocklab.repone.inventory.domain.repositories.StoreSupplierRepository;

/** Keeps the local copy of the suppliers of each store up to date (from SupplierLinked). */
@Service
public class LinkStoreSupplierCommandService {

  private final StoreSupplierRepository storeSupplierRepository;

  public LinkStoreSupplierCommandService(StoreSupplierRepository storeSupplierRepository) {
    this.storeSupplierRepository = storeSupplierRepository;
  }

  @Transactional
  public void handle(UUID storeId, UUID supplierId, String name, boolean registered) {
    StoreSupplierId id = new StoreSupplierId(storeId, supplierId);
    StoreSupplier supplier =
        storeSupplierRepository
            .findById(id)
            .map(
                existing -> {
                  existing.update(name, registered);
                  return existing;
                })
            .orElseGet(() -> new StoreSupplier(id, name, registered));
    storeSupplierRepository.save(supplier);
  }
}
