package pe.stocklab.repone.inventory.domain.repositories;

import java.util.Optional;
import java.util.UUID;
import pe.stocklab.repone.inventory.domain.model.entities.ProductSupplier;

public interface ProductSupplierRepository {

  Optional<ProductSupplier> findByProductId(UUID productId);

  ProductSupplier save(ProductSupplier productSupplier);
}
