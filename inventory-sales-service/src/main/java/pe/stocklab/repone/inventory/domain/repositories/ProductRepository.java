package pe.stocklab.repone.inventory.domain.repositories;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import pe.stocklab.repone.inventory.domain.model.aggregates.Product;
import pe.stocklab.repone.inventory.domain.model.views.ProductStockView;

public interface ProductRepository {

  Product save(Product product);

  boolean existsByStoreIdAndSku(UUID storeId, String sku);

  List<Product> findAllByStoreIdAndIdIn(UUID storeId, Collection<UUID> productIds);

  Optional<Product> findByStoreIdAndId(UUID storeId, UUID productId);

  Optional<ProductStockView> findViewByStoreIdAndId(UUID storeId, UUID productId);

  /** Products of the store with their stock, filtered by name, barcode or sku when query has text. */
  Page<ProductStockView> findWithStock(UUID storeId, String query, Pageable pageable);
}
