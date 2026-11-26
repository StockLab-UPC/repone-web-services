package pe.stocklab.repone.replenishment.domain.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import pe.stocklab.repone.replenishment.domain.exceptions.InvalidOrderOperationException;
import pe.stocklab.repone.replenishment.domain.model.aggregates.Order;
import pe.stocklab.repone.replenishment.domain.model.events.OrderCancelled;
import pe.stocklab.repone.replenishment.domain.model.events.OrderSent;
import pe.stocklab.repone.replenishment.domain.model.events.ReceiptConfirmed;
import pe.stocklab.repone.replenishment.domain.model.factories.OrderFactory;
import pe.stocklab.repone.replenishment.domain.model.valueobjects.DraftOrderLine;
import pe.stocklab.repone.replenishment.domain.model.valueobjects.OrderStatus;
import pe.stocklab.repone.shared.domain.DomainRuleViolationException;

class OrderTest {

  private static final UUID STORE = UUID.randomUUID();
  private static final UUID OIL = UUID.randomUUID();
  private static final UUID RICE = UUID.randomUUID();
  private static final Instant NOW = Instant.parse("2026-11-09T15:00:00Z");

  private Order order() {
    return new Order(
        STORE,
        UUID.randomUUID(),
        "Distribuidora Lima Norte",
        List.of(
            new DraftOrderLine(OIL, "Aceite Primor 1L", "AC-PRI-1L", 12, new BigDecimal("11.90")),
            new DraftOrderLine(
                RICE, "Arroz Costeño 1kg", "AR-COS-1K", 10, new BigDecimal("5.20"))));
  }

  @Test
  void startsAsDraftAndAddsUpItsLines() {
    Order order = order();

    assertThat(order.getStatus()).isEqualTo(OrderStatus.DRAFT);
    assertThat(order.total()).isEqualByComparingTo("194.80");
    assertThat(order.pendingQuantity()).isEqualTo(22);
  }

  @Test
  void sendingThroughThePlatformPublishesOrderSent() {
    Order order = order();

    order.send(NOW, true);

    assertThat(order.getStatus()).isEqualTo(OrderStatus.SENT);
    assertThat(order.getIssuedAt()).isEqualTo(NOW);
    assertThat(order.pullDomainEvents()).hasSize(1).first().isInstanceOf(OrderSent.class);
  }

  @Test
  void sendingByWhatsAppDoesNotPublishAnEvent() {
    Order order = order();

    order.send(NOW, false);

    assertThat(order.getStatus()).isEqualTo(OrderStatus.SENT);
    assertThat(order.pullDomainEvents()).isEmpty();
  }

  @Test
  void aPartialReceiptKeepsTheDifferenceUntilEverythingArrives() {
    Order order = order();
    order.send(NOW, true);

    UUID first = UUID.randomUUID();
    order.receive(first, Map.of(OIL, 8), NOW);
    assertThat(order.getStatus()).isEqualTo(OrderStatus.SENT);
    assertThat(order.pendingQuantity()).isEqualTo(22);
    assertThatThrownBy(() -> order.receive(UUID.randomUUID(), Map.of(OIL, 1), NOW))
        .isInstanceOf(InvalidOrderOperationException.class);
    assertThat(order.confirmReceipt(first)).isTrue();
    assertThat(order.confirmReceipt(first)).isFalse();

    assertThat(order.getStatus()).isEqualTo(OrderStatus.PARTIALLY_RECEIVED);
    assertThat(order.pendingQuantity()).isEqualTo(14);

    UUID second = UUID.randomUUID();
    order.receive(second, Map.of(OIL, 4, RICE, 10), NOW.plusSeconds(60));
    assertThat(order.getStatus()).isEqualTo(OrderStatus.PARTIALLY_RECEIVED);
    assertThat(order.confirmReceipt(second)).isTrue();

    assertThat(order.getStatus()).isEqualTo(OrderStatus.RECEIVED);
    assertThat(order.pendingQuantity()).isZero();
    assertThat(order.getReceipts()).hasSize(2);
    assertThat(order.pullDomainEvents())
        .filteredOn(ReceiptConfirmed.class::isInstance)
        .hasSize(2);
  }

  @Test
  void cannotReceiveMoreThanWhatIsPending() {
    Order order = order();
    order.send(NOW, true);

    assertThatThrownBy(() -> order.receive(UUID.randomUUID(), Map.of(OIL, 13), NOW))
        .isInstanceOf(InvalidOrderOperationException.class)
        .extracting("code")
        .isEqualTo("RECEIPT_EXCEEDS_PENDING");
    assertThat(order.pendingQuantity()).isEqualTo(22);
  }

  @Test
  void aDraftCannotReceiveGoods() {
    Order order = order();

    assertThatThrownBy(() -> order.receive(UUID.randomUUID(), Map.of(OIL, 1), NOW))
        .isInstanceOf(InvalidOrderOperationException.class)
        .extracting("code")
        .isEqualTo("ORDER_NOT_RECEIVABLE");
  }

  @Test
  void theDistributorAcceptsASentOrderOnce() {
    Order order = order();
    order.send(NOW, true);

    assertThat(order.accept(NOW)).isTrue();
    assertThat(order.accept(NOW)).isFalse();
    assertThat(order.getStatus()).isEqualTo(OrderStatus.ACCEPTED);
  }

  @Test
  void anOrderWithReceivedGoodsCannotBeCancelled() {
    Order order = order();
    order.send(NOW, true);
    order.receive(UUID.randomUUID(), Map.of(RICE, 2), NOW);

    assertThatThrownBy(() -> order.cancel(NOW))
        .isInstanceOf(InvalidOrderOperationException.class)
        .extracting("code")
        .isEqualTo("ORDER_NOT_CANCELLABLE");
  }

  @Test
  void cancellingASentOrderTellsTheSupplier() {
    Order order = order();
    order.send(NOW, true);
    order.pullDomainEvents();

    order.cancel(NOW);

    assertThat(order.getStatus()).isEqualTo(OrderStatus.CANCELLED);
    assertThat(order.pullDomainEvents()).hasSize(1).first().isInstanceOf(OrderCancelled.class);
  }

  @Test
  void theFactoryBuildsOneOrderPerSupplierAndMergesRepeatedProducts() {
    UUID limaNorte = UUID.randomUUID();
    UUID donPepe = UUID.randomUUID();
    UUID crackers = UUID.randomUUID();
    Map<UUID, UUID> supplierOf = Map.of(OIL, limaNorte, RICE, limaNorte, crackers, donPepe);

    List<Order> orders =
        OrderFactory.createPerSupplier(
            STORE,
            List.of(
                new DraftOrderLine(OIL, "Aceite Primor 1L", "AC", 10, BigDecimal.TEN),
                new DraftOrderLine(crackers, "Galletas Soda", "GA", 20, BigDecimal.ONE),
                new DraftOrderLine(OIL, "Aceite Primor 1L", "AC", 2, BigDecimal.TEN)),
            supplierOf::get,
            supplierId -> null);

    assertThat(orders).hasSize(2);
    Order oilOrder =
        orders.stream().filter(o -> o.getSupplierId().equals(limaNorte)).findFirst().orElseThrow();
    assertThat(oilOrder.getLines()).hasSize(1);
    assertThat(oilOrder.getLines().get(0).getQuantity()).isEqualTo(12);
  }

  @Test
  void theFactoryRejectsAnEmptyList() {
    assertThatThrownBy(
            () -> OrderFactory.createPerSupplier(STORE, List.of(), id -> id, id -> null))
        .isInstanceOf(DomainRuleViolationException.class);
  }
}
