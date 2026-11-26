package pe.stocklab.repone.inventory.application.queryservices;

import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.stocklab.repone.inventory.domain.model.views.ProductStockView;
import pe.stocklab.repone.inventory.domain.repositories.ProductRepository;

/** US03 and US05: inventory of the store, with search by name, barcode or sku. */
@Service
public class ProductQueryService {

  static final int MAX_PAGE_SIZE = 100;

  private final ProductRepository productRepository;

  public ProductQueryService(ProductRepository productRepository) {
    this.productRepository = productRepository;
  }

  @Transactional(readOnly = true)
  public Page<ProductStockView> search(UUID storeId, String query, int page, int size) {
    PageRequest pageRequest = PageRequest.of(Math.max(page, 0), Math.clamp(size, 1, MAX_PAGE_SIZE));
    String term = query == null || query.isBlank() ? null : query.trim();
    return productRepository.findWithStock(storeId, term, pageRequest);
  }
}
