package pe.stocklab.repone.inventory.application.commandservices;

import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.stocklab.repone.inventory.application.outbox.IntegrationEventOutbox;
import pe.stocklab.repone.inventory.domain.model.entities.ProductSupplier;
import pe.stocklab.repone.inventory.domain.model.events.ProductSupplierAssigned;
import pe.stocklab.repone.inventory.domain.model.valueobjects.StoreSupplierId;
import pe.stocklab.repone.inventory.domain.model.views.ProductStockView;
import pe.stocklab.repone.inventory.domain.repositories.ProductRepository;
import pe.stocklab.repone.inventory.domain.repositories.ProductSupplierRepository;
import pe.stocklab.repone.inventory.domain.repositories.StoreSupplierRepository;
import pe.stocklab.repone.shared.error.ResourceNotFoundException;
import pe.stocklab.repone.shared.events.EventEnvelope;

/** US13: records which supplier brings a product, so the purchase order can be split by supplier. */
@Service
public class AssignProductSupplierCommandService {

  private final ProductRepository productRepository;
  private final ProductSupplierRepository productSupplierRepository;
  private final StoreSupplierRepository storeSupplierRepository;
  private final IntegrationEventOutbox outbox;

  public AssignProductSupplierCommandService(
      ProductRepository productRepository,
      ProductSupplierRepository productSupplierRepository,
      StoreSupplierRepository storeSupplierRepository,
      IntegrationEventOutbox outbox) {
    this.productRepository = productRepository;
    this.productSupplierRepository = productSupplierRepository;
    this.storeSupplierRepository = storeSupplierRepository;
    this.outbox = outbox;
  }

  @Transactional
  public ProductStockView handle(UUID storeId, UUID productId, UUID supplierId) {
    productRepository
        .findByStoreIdAndId(storeId, productId)
        .orElseThrow(ProductLookups::productNotFound);
    storeSupplierRepository
        .findById(new StoreSupplierId(storeId, supplierId))
        .orElseThrow(
            () ->
                new ResourceNotFoundException(
                    "SUPPLIER_NOT_FOUND", "Ese proveedor no está registrado en su local"));
    ProductSupplier assignment =
        productSupplierRepository
            .findByProductId(productId)
            .map(
                existing -> {
                  existing.assignTo(supplierId);
                  return existing;
                })
            .orElseGet(() -> new ProductSupplier(productId, supplierId));
    productSupplierRepository.save(assignment);
    outbox.append(
        productId,
        EventEnvelope.of(
            ProductSupplierAssigned.TYPE,
            storeId,
            new ProductSupplierAssigned(storeId, productId, supplierId)));
    return productRepository
        .findViewByStoreIdAndId(storeId, productId)
        .orElseThrow(ProductLookups::productNotFound);
  }
}
