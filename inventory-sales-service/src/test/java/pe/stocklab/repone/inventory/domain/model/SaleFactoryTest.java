package pe.stocklab.repone.inventory.domain.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import pe.stocklab.repone.inventory.domain.model.aggregates.Sale;
import pe.stocklab.repone.inventory.domain.model.events.SaleRegistered;
import pe.stocklab.repone.inventory.domain.model.factories.SaleFactory;
import pe.stocklab.repone.inventory.domain.model.valueobjects.SaleLine;
import pe.stocklab.repone.shared.domain.DomainRuleViolationException;

class SaleFactoryTest {

  private static final UUID STORE_ID = UUID.randomUUID();
  private static final UUID MILK = UUID.fromString("00000000-0000-4000-8000-0000000000a1");
  private static final UUID RICE = UUID.fromString("00000000-0000-4000-8000-0000000000a2");

  @Test
  void calculatesTheTotalOfTheLines() {
    Sale sale =
        SaleFactory.create(
            STORE_ID,
            UUID.randomUUID(),
            null,
            Instant.now(),
            List.of(
                new SaleLine(MILK, 2, new BigDecimal("4.20")),
                new SaleLine(RICE, 1, new BigDecimal("5.2"))));

    assertThat(sale.total()).isEqualByComparingTo("13.60");
    assertThat(sale.getStatus().name()).isEqualTo("CONFIRMED");
  }

  @Test
  void groupsTheUnitsOfARepeatedProductInIdOrder() {
    Sale sale =
        SaleFactory.create(
            STORE_ID,
            UUID.randomUUID(),
            null,
            Instant.now(),
            List.of(
                new SaleLine(RICE, 1, BigDecimal.ONE),
                new SaleLine(MILK, 2, BigDecimal.ONE),
                new SaleLine(RICE, 3, BigDecimal.ONE)));

    assertThat(sale.unitsByProduct()).containsExactly(
        org.assertj.core.api.Assertions.entry(MILK, 2),
        org.assertj.core.api.Assertions.entry(RICE, 4));
  }

  @Test
  void raisesTheSaleRegisteredEvent() {
    Sale sale =
        SaleFactory.create(
            STORE_ID, UUID.randomUUID(), null, Instant.now(), List.of(new SaleLine(MILK, 1, BigDecimal.TEN)));

    assertThat(sale.pullDomainEvents()).singleElement().isInstanceOf(SaleRegistered.class);
    assertThat(sale.pullDomainEvents()).isEmpty();
  }

  @Test
  void rejectsASaleWithoutLines() {
    assertThatThrownBy(
            () -> SaleFactory.create(STORE_ID, UUID.randomUUID(), null, Instant.now(), List.of()))
        .isInstanceOf(DomainRuleViolationException.class);
  }

  @Test
  void rejectsANonPositiveQuantity() {
    assertThatThrownBy(
            () ->
                SaleFactory.create(
                    STORE_ID,
                    UUID.randomUUID(),
                    null,
                    Instant.now(),
                    List.of(new SaleLine(MILK, 0, BigDecimal.ONE))))
        .isInstanceOf(DomainRuleViolationException.class);
  }

  @Test
  void rejectsASaleDatedInTheFuture() {
    assertThatThrownBy(
            () ->
                SaleFactory.create(
                    STORE_ID,
                    UUID.randomUUID(),
                    null,
                    Instant.now().plus(Duration.ofHours(1)),
                    List.of(new SaleLine(MILK, 1, BigDecimal.ONE))))
        .isInstanceOf(DomainRuleViolationException.class);
  }
}
