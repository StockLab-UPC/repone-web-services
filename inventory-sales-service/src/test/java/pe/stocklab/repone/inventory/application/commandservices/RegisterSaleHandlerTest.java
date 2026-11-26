package pe.stocklab.repone.inventory.application.commandservices;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.transaction.support.TransactionCallback;
import org.springframework.transaction.support.TransactionTemplate;
import pe.stocklab.repone.inventory.application.outbox.IntegrationEventOutbox;
import pe.stocklab.repone.inventory.domain.model.aggregates.Product;
import pe.stocklab.repone.inventory.domain.model.aggregates.Sale;
import pe.stocklab.repone.inventory.domain.model.entities.Stock;
import pe.stocklab.repone.inventory.domain.model.factories.SaleFactory;
import pe.stocklab.repone.inventory.domain.model.valueobjects.SaleLine;
import pe.stocklab.repone.inventory.domain.repositories.LotRepository;
import pe.stocklab.repone.inventory.domain.repositories.ProductRepository;
import pe.stocklab.repone.inventory.domain.repositories.SaleRepository;
import pe.stocklab.repone.inventory.domain.repositories.StockMovementRepository;
import pe.stocklab.repone.inventory.domain.repositories.StockRepository;
import pe.stocklab.repone.shared.error.ConflictException;
import pe.stocklab.repone.shared.error.ResourceNotFoundException;

class RegisterSaleHandlerTest {

  private static final UUID STORE_ID = UUID.randomUUID();
  private static final UUID CLIENT_SALE_ID = UUID.randomUUID();

  private final ProductRepository productRepository = mock(ProductRepository.class);
  private final StockRepository stockRepository = mock(StockRepository.class);
  private final SaleRepository saleRepository = mock(SaleRepository.class);
  private final StockMovementRepository movementRepository = mock(StockMovementRepository.class);
  private final LotRepository lotRepository = mock(LotRepository.class);
  private final IntegrationEventOutbox outbox = mock(IntegrationEventOutbox.class);
  private final TransactionTemplate transactionTemplate = mock(TransactionTemplate.class);
  private RegisterSaleHandler handler;
  private Product milk;

  @BeforeEach
  @SuppressWarnings("unchecked")
  void setUp() {
    when(transactionTemplate.execute(any()))
        .thenAnswer(invocation -> invocation.<TransactionCallback<?>>getArgument(0).doInTransaction(null));
    handler =
        new RegisterSaleHandler(
            productRepository,
            stockRepository,
            saleRepository,
            movementRepository,
            lotRepository,
            outbox,
            transactionTemplate);
    milk = new Product(STORE_ID, "LG-400", null, "Leche Gloria 400g", new BigDecimal("4.20"));
    when(saleRepository.findByStoreIdAndClientSaleId(STORE_ID, CLIENT_SALE_ID))
        .thenReturn(Optional.empty());
    when(productRepository.findAllByStoreIdAndIdIn(any(), any())).thenReturn(List.of(milk));
  }

  @Test
  void discountsTheStockAndStoresTheEvents() {
    Stock stock = new Stock(milk.getId(), 10, 2);
    when(stockRepository.lockAllByProductIds(any())).thenReturn(List.of(stock));

    SaleRegistrationResult result = handler.handle(command(2));

    assertThat(result.replayed()).isFalse();
    assertThat(result.sale().total()).isEqualByComparingTo("8.40");
    assertThat(stock.getQuantity()).isEqualTo(8);
    verify(saleRepository).save(result.sale());
  }

  @Test
  void rejectsTheWholeSaleWhenStockIsMissing() {
    when(stockRepository.lockAllByProductIds(any())).thenReturn(List.of(new Stock(milk.getId(), 1, 0)));

    assertThatThrownBy(() -> handler.handle(command(3)))
        .isInstanceOf(ConflictException.class)
        .hasMessageContaining("Leche Gloria 400g");
    verify(saleRepository, never()).save(any());
    verifyNoInteractions(outbox);
  }

  @Test
  void returnsTheOriginalSaleWhenTheClientSaleIdRepeats() {
    Sale original =
        SaleFactory.create(
            STORE_ID,
            CLIENT_SALE_ID,
            null,
            Instant.now(),
            List.of(new SaleLine(milk.getId(), 2, new BigDecimal("4.20"))));
    when(saleRepository.findByStoreIdAndClientSaleId(STORE_ID, CLIENT_SALE_ID))
        .thenReturn(Optional.of(original));

    SaleRegistrationResult result = handler.handle(command(2));

    assertThat(result.replayed()).isTrue();
    assertThat(result.sale()).isSameAs(original);
    verifyNoInteractions(stockRepository, outbox);
  }

  @Test
  void reportsAProductOfAnotherStoreAsNotFound() {
    when(productRepository.findAllByStoreIdAndIdIn(any(), any())).thenReturn(List.of());

    assertThatThrownBy(() -> handler.handle(command(1)))
        .isInstanceOf(ResourceNotFoundException.class);
    verifyNoInteractions(stockRepository);
  }

  private RegisterSaleCommand command(int units) {
    return new RegisterSaleCommand(
        STORE_ID,
        CLIENT_SALE_ID,
        null,
        Instant.now(),
        List.of(new SaleLine(milk.getId(), units, new BigDecimal("4.20"))));
  }
}
