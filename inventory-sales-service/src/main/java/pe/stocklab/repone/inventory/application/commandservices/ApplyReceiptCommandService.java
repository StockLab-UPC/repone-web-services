package pe.stocklab.repone.inventory.application.commandservices;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.stocklab.repone.inventory.application.outbox.IntegrationEventOutbox;
import pe.stocklab.repone.inventory.domain.model.aggregates.Product;
import pe.stocklab.repone.inventory.domain.model.entities.ReceiptApplication;
import pe.stocklab.repone.inventory.domain.model.entities.Stock;
import pe.stocklab.repone.inventory.domain.model.entities.StockMovement;
import pe.stocklab.repone.inventory.domain.model.events.StockChanged;
import pe.stocklab.repone.inventory.domain.model.valueobjects.MovementReason;
import pe.stocklab.repone.inventory.domain.repositories.ProductRepository;
import pe.stocklab.repone.inventory.domain.repositories.ReceiptApplicationRepository;
import pe.stocklab.repone.inventory.domain.repositories.StockMovementRepository;
import pe.stocklab.repone.inventory.domain.repositories.StockRepository;
import pe.stocklab.repone.shared.events.EventEnvelope;

/**
 * US16: raises the stock with the goods received. A receipt is applied exactly once per receiptId
 * (receipt_applications), even if the event arrives twice (QA06).
 */
@Service
public class ApplyReceiptCommandService {

  private final ReceiptApplicationRepository receiptApplicationRepository;
  private final ProductRepository productRepository;
  private final StockRepository stockRepository;
  private final StockMovementRepository movementRepository;
  private final IntegrationEventOutbox outbox;

  public ApplyReceiptCommandService(
      ReceiptApplicationRepository receiptApplicationRepository,
      ProductRepository productRepository,
      StockRepository stockRepository,
      StockMovementRepository movementRepository,
      IntegrationEventOutbox outbox) {
    this.receiptApplicationRepository = receiptApplicationRepository;
    this.productRepository = productRepository;
    this.stockRepository = stockRepository;
    this.movementRepository = movementRepository;
    this.outbox = outbox;
  }

  /** Returns false when the receipt had already been applied. */
  @Transactional
  public boolean handle(ApplyReceiptCommand command) {
    if (receiptApplicationRepository.existsByReceiptId(command.receiptId())) {
      return false;
    }
    receiptApplicationRepository.save(
        new ReceiptApplication(command.receiptId(), command.orderId()));

    Map<UUID, Integer> unitsByProduct = new TreeMap<>();
    command.lines().stream()
        .filter(line -> line.quantity() > 0)
        .forEach(line -> unitsByProduct.merge(line.productId(), line.quantity(), Integer::sum));
    Set<UUID> ownProducts =
        productRepository
            .findAllByStoreIdAndIdIn(command.storeId(), unitsByProduct.keySet())
            .stream()
            .map(Product::getId)
            .collect(Collectors.toSet());
    if (unitsByProduct.isEmpty() || !ownProducts.equals(unitsByProduct.keySet())) {
      throw new IllegalStateException("Receipt contains missing or unauthorized products");
    }
    List<Stock> stocks = stockRepository.lockAllByProductIds(unitsByProduct.keySet());
    if (stocks.size() != unitsByProduct.size()) {
      throw new IllegalStateException("Receipt contains products without stock records");
    }
    List<StockMovement> movements = new ArrayList<>();
    for (Stock stock : stocks) {
      int units = unitsByProduct.get(stock.getProductId());
      stock.increase(units);
      movements.add(StockMovement.receipt(stock.getProductId(), units, command.receiptId()));
      outbox.append(
          stock.getProductId(),
          EventEnvelope.of(
              StockChanged.TYPE,
              command.storeId(),
              StockChanged.of(command.storeId(), stock, MovementReason.RECEIPT)));
    }
    movementRepository.saveAll(movements);
    outbox.append(command.orderId(), EventEnvelope.of("ReceiptApplied", command.storeId(),
        new ReceiptApplied(command.storeId(), command.orderId(), command.receiptId())));
    return true;
  }

  public record ReceiptApplied(UUID storeId, UUID orderId, UUID receiptId) {}
}
