package pe.stocklab.repone.inventory.application.commandservices;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;
import pe.stocklab.repone.inventory.application.outbox.IntegrationEventOutbox;
import pe.stocklab.repone.inventory.domain.exceptions.InsufficientStockException;
import pe.stocklab.repone.inventory.domain.model.aggregates.Product;
import pe.stocklab.repone.inventory.domain.model.aggregates.Sale;
import pe.stocklab.repone.inventory.domain.model.entities.Lot;
import pe.stocklab.repone.inventory.domain.model.entities.Stock;
import pe.stocklab.repone.inventory.domain.model.entities.StockMovement;
import pe.stocklab.repone.inventory.domain.model.events.LotChanged;
import pe.stocklab.repone.inventory.domain.model.events.SaleRegistered;
import pe.stocklab.repone.inventory.domain.model.events.StockChanged;
import pe.stocklab.repone.inventory.domain.model.factories.SaleFactory;
import pe.stocklab.repone.inventory.domain.model.valueobjects.MovementReason;
import pe.stocklab.repone.inventory.domain.repositories.LotRepository;
import pe.stocklab.repone.inventory.domain.repositories.ProductRepository;
import pe.stocklab.repone.inventory.domain.repositories.SaleRepository;
import pe.stocklab.repone.inventory.domain.repositories.StockMovementRepository;
import pe.stocklab.repone.inventory.domain.repositories.StockRepository;
import pe.stocklab.repone.shared.error.ConflictException;
import pe.stocklab.repone.shared.error.ResourceNotFoundException;
import pe.stocklab.repone.shared.events.EventEnvelope;

/**
 * US04: saves the sale, its lines, the stock movements, the new stock and the outbox events in a
 * single ACID transaction. If one product lacks stock nothing is saved. Units are taken from the
 * lots that expire first (FEFO, US11).
 */
@Service
public class RegisterSaleHandler {

  private final ProductRepository productRepository;
  private final StockRepository stockRepository;
  private final SaleRepository saleRepository;
  private final StockMovementRepository movementRepository;
  private final LotRepository lotRepository;
  private final IntegrationEventOutbox outbox;
  private final TransactionTemplate transactionTemplate;

  public RegisterSaleHandler(
      ProductRepository productRepository,
      StockRepository stockRepository,
      SaleRepository saleRepository,
      StockMovementRepository movementRepository,
      LotRepository lotRepository,
      IntegrationEventOutbox outbox,
      TransactionTemplate transactionTemplate) {
    this.productRepository = productRepository;
    this.stockRepository = stockRepository;
    this.saleRepository = saleRepository;
    this.movementRepository = movementRepository;
    this.lotRepository = lotRepository;
    this.outbox = outbox;
    this.transactionTemplate = transactionTemplate;
  }

  public SaleRegistrationResult handle(RegisterSaleCommand command) {
    try {
      return transactionTemplate.execute(status -> register(command));
    } catch (DataIntegrityViolationException e) {
      // A concurrent request with the same clientSaleId committed first: answer with its result.
      return findRegistered(command).map(SaleRegistrationResult::replayed).orElseThrow(() -> e);
    }
  }

  private SaleRegistrationResult register(RegisterSaleCommand command) {
    Optional<Sale> registered = findRegistered(command);
    if (registered.isPresent()) {
      return SaleRegistrationResult.replayed(registered.get());
    }
    Sale sale =
        SaleFactory.create(
            command.storeId(),
            command.clientSaleId(),
            command.deviceId(),
            command.soldAt(),
            command.lines());
    Map<UUID, Integer> unitsByProduct = sale.unitsByProduct();
    Map<UUID, Product> products = loadProductsOfStore(command.storeId(), unitsByProduct);
    List<Stock> stocks = stockRepository.lockAllByProductIds(unitsByProduct.keySet());

    // Another device may have sent this sale while we waited for the stock locks.
    registered = findRegistered(command);
    if (registered.isPresent()) {
      return SaleRegistrationResult.replayed(registered.get());
    }

    List<StockMovement> movements = new ArrayList<>();
    for (Stock stock : stocks) {
      int units = unitsByProduct.get(stock.getProductId());
      try {
        stock.decrease(units);
      } catch (InsufficientStockException e) {
        throw insufficientStock(products.get(e.getProductId()), e);
      }
      movements.add(StockMovement.sale(stock.getProductId(), units, sale.getId()));
    }

    List<Lot> changedLots = takeFromLots(unitsByProduct);

    if (command.offline()) {
      sale.markSynced(Instant.now());
    }
    List<Object> events = sale.pullDomainEvents();
    saleRepository.save(sale);
    movementRepository.saveAll(movements);
    events.stream()
        .filter(SaleRegistered.class::isInstance)
        .forEach(
            event ->
                outbox.append(
                    sale.getId(),
                    EventEnvelope.of(SaleRegistered.TYPE, command.storeId(), event)));
    stocks.forEach(
        stock ->
            outbox.append(
                stock.getProductId(),
                EventEnvelope.of(
                    StockChanged.TYPE,
                    command.storeId(),
                    StockChanged.of(command.storeId(), stock, MovementReason.SALE))));
    changedLots.forEach(
        lot ->
            outbox.append(
                lot.getId(),
                EventEnvelope.of(
                    LotChanged.TYPE, command.storeId(), LotChanged.of(command.storeId(), lot))));
    return SaleRegistrationResult.created(sale);
  }

  /** FEFO: the units sold leave the lots that expire first. Returns the lots that changed. */
  private List<Lot> takeFromLots(Map<UUID, Integer> unitsByProduct) {
    Map<UUID, Integer> pending = new HashMap<>(unitsByProduct);
    List<Lot> changed = new ArrayList<>();
    for (Lot lot : lotRepository.findAvailableByProductIds(unitsByProduct.keySet())) {
      int units = pending.getOrDefault(lot.getProductId(), 0);
      int taken = units > 0 ? lot.consume(units) : 0;
      if (taken > 0) {
        pending.put(lot.getProductId(), units - taken);
        changed.add(lot);
      }
    }
    return changed;
  }

  private Optional<Sale> findRegistered(RegisterSaleCommand command) {
    if (command.clientSaleId() == null) {
      return Optional.empty();
    }
    return saleRepository.findByStoreIdAndClientSaleId(command.storeId(), command.clientSaleId());
  }

  private Map<UUID, Product> loadProductsOfStore(UUID storeId, Map<UUID, Integer> unitsByProduct) {
    Map<UUID, Product> products =
        productRepository.findAllByStoreIdAndIdIn(storeId, unitsByProduct.keySet()).stream()
            .collect(Collectors.toMap(Product::getId, Function.identity()));
    if (products.size() != unitsByProduct.size()) {
      // Products of another store are reported as missing, like any other resource (ADR02).
      throw new ResourceNotFoundException(
          "PRODUCT_NOT_FOUND", "Uno de los productos de la venta no existe en su local");
    }
    return products;
  }

  private static ConflictException insufficientStock(Product product, InsufficientStockException e) {
    String name = product == null ? "un producto" : product.getName();
    return new ConflictException(
        "INSUFFICIENT_STOCK",
        "No hay stock suficiente de %s: quedan %d y la venta pide %d"
            .formatted(name, e.getAvailable(), e.getRequested()));
  }
}
