package pe.stocklab.repone.inventory.application.commandservices;

import java.util.List;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.stocklab.repone.inventory.application.outbox.IntegrationEventOutbox;
import pe.stocklab.repone.inventory.domain.model.aggregates.Product;
import pe.stocklab.repone.inventory.domain.model.entities.Stock;
import pe.stocklab.repone.inventory.domain.model.entities.StockMovement;
import pe.stocklab.repone.inventory.domain.model.events.ProductRegistered;
import pe.stocklab.repone.inventory.domain.model.events.StockChanged;
import pe.stocklab.repone.inventory.domain.model.valueobjects.MovementReason;
import pe.stocklab.repone.inventory.domain.model.views.ProductStockView;
import pe.stocklab.repone.inventory.domain.repositories.ProductRepository;
import pe.stocklab.repone.inventory.domain.repositories.StockMovementRepository;
import pe.stocklab.repone.inventory.domain.repositories.StockRepository;
import pe.stocklab.repone.shared.error.ConflictException;
import pe.stocklab.repone.shared.events.EventEnvelope;

/** US02: registers a product with its initial stock and reorder point. */
@Service
public class RegisterProductCommandService {

  private final ProductRepository productRepository;
  private final StockRepository stockRepository;
  private final StockMovementRepository movementRepository;
  private final IntegrationEventOutbox outbox;

  public RegisterProductCommandService(
      ProductRepository productRepository,
      StockRepository stockRepository,
      StockMovementRepository movementRepository,
      IntegrationEventOutbox outbox) {
    this.productRepository = productRepository;
    this.stockRepository = stockRepository;
    this.movementRepository = movementRepository;
    this.outbox = outbox;
  }

  @Transactional
  public ProductStockView handle(RegisterProductCommand command) {
    Product product =
        new Product(
            command.storeId(), command.sku(), command.barcode(), command.name(), command.price());
    if (productRepository.existsByStoreIdAndSku(command.storeId(), product.getSku())) {
      throw duplicatedSku(product.getSku());
    }
    try {
      productRepository.save(product);
    } catch (DataIntegrityViolationException e) {
      throw duplicatedSku(product.getSku());
    }
    Stock stock =
        stockRepository.save(
            new Stock(product.getId(), command.initialStock(), command.reorderPoint()));
    if (command.initialStock() > 0) {
      movementRepository.saveAll(
          List.of(StockMovement.initialStock(product.getId(), command.initialStock())));
    }
    outbox.append(
        product.getId(),
        EventEnvelope.of(
            ProductRegistered.TYPE,
            command.storeId(),
            new ProductRegistered(
                command.storeId(),
                product.getId(),
                product.getSku(),
                product.getBarcode(),
                product.getName(),
                product.getPrice(),
                stock.getQuantity(),
                stock.getReorderPoint(),
                null)));
    outbox.append(
        product.getId(),
        EventEnvelope.of(
            StockChanged.TYPE,
            command.storeId(),
            StockChanged.of(command.storeId(), stock, MovementReason.INITIAL_STOCK)));
    return new ProductStockView(
        product.getId(),
        product.getSku(),
        product.getBarcode(),
        product.getName(),
        product.getPrice(),
        stock.getQuantity(),
        stock.getReorderPoint(),
        null);
  }

  private static ConflictException duplicatedSku(String sku) {
    return new ConflictException(
        "PRODUCT_SKU_ALREADY_EXISTS", "Ya existe un producto con el código " + sku + " en su local");
  }
}
