package pe.stocklab.repone.inventory.application.commandservices;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.stocklab.repone.inventory.application.outbox.IntegrationEventOutbox;
import pe.stocklab.repone.inventory.domain.model.aggregates.Product;
import pe.stocklab.repone.inventory.domain.model.entities.Lot;
import pe.stocklab.repone.inventory.domain.model.entities.Stock;
import pe.stocklab.repone.inventory.domain.model.events.LotRegistered;
import pe.stocklab.repone.inventory.domain.model.views.LotView;
import pe.stocklab.repone.inventory.domain.repositories.LotRepository;
import pe.stocklab.repone.inventory.domain.repositories.ProductRepository;
import pe.stocklab.repone.inventory.domain.repositories.StockRepository;
import pe.stocklab.repone.shared.error.ConflictException;
import pe.stocklab.repone.shared.events.EventEnvelope;

/**
 * US11: records the expiration date of units already in stock. The units of all lots of a product
 * can never be more than its stock.
 */
@Service
public class RegisterLotCommandService {

  private final ProductRepository productRepository;
  private final StockRepository stockRepository;
  private final LotRepository lotRepository;
  private final IntegrationEventOutbox outbox;

  public RegisterLotCommandService(
      ProductRepository productRepository,
      StockRepository stockRepository,
      LotRepository lotRepository,
      IntegrationEventOutbox outbox) {
    this.productRepository = productRepository;
    this.stockRepository = stockRepository;
    this.lotRepository = lotRepository;
    this.outbox = outbox;
  }

  @Transactional
  public LotView handle(RegisterLotCommand command) {
    Product product =
        productRepository
            .findByStoreIdAndId(command.storeId(), command.productId())
            .orElseThrow(ProductLookups::productNotFound);
    Stock stock =
        stockRepository
            .lockAllByProductIds(List.of(product.getId()))
            .stream()
            .findFirst()
            .orElseThrow(ProductLookups::productNotFound);
    Lot lot = new Lot(product.getId(), command.expiresOn(), command.quantity());
    int withoutDate = stock.getQuantity() - lotRepository.sumRemainingByProductId(product.getId());
    if (command.quantity() > withoutDate) {
      throw new ConflictException(
          "LOT_EXCEEDS_STOCK",
          "Solo %d unidades de %s no tienen fecha de vencimiento registrada"
              .formatted(Math.max(withoutDate, 0), product.getName()));
    }
    lotRepository.save(lot);
    outbox.append(
        lot.getId(),
        EventEnvelope.of(
            LotRegistered.TYPE, command.storeId(), LotRegistered.of(command.storeId(), lot)));
    return new LotView(
        lot.getId(),
        product.getId(),
        product.getName(),
        lot.getExpiresOn(),
        lot.getRemainingQuantity());
  }
}
