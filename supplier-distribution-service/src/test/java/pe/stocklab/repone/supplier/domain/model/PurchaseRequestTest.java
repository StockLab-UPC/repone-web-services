package pe.stocklab.repone.supplier.domain.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import pe.stocklab.repone.shared.domain.DomainRuleViolationException;
import pe.stocklab.repone.supplier.domain.model.aggregates.PurchaseRequest;
import pe.stocklab.repone.supplier.domain.model.events.PurchaseRequestAccepted;
import pe.stocklab.repone.supplier.domain.model.valueobjects.PurchaseRequestLine;
import pe.stocklab.repone.supplier.domain.model.valueobjects.PurchaseRequestStatus;

class PurchaseRequestTest {

  private final PurchaseRequest request =
      new PurchaseRequest(
          UUID.randomUUID(),
          UUID.randomUUID(),
          UUID.randomUUID(),
          Instant.now(),
          new BigDecimal("142.80"),
          List.of(
              new PurchaseRequestLine(
                  1,
                  UUID.randomUUID(),
                  "Aceite Primor 1L",
                  "AC-PRI-1L",
                  12,
                  new BigDecimal("11.90"))));

  @Test
  void acceptingRaisesTheEventOnlyOnce() {
    assertThat(request.accept(Instant.now())).isTrue();
    assertThat(request.accept(Instant.now())).isFalse();

    assertThat(request.getStatus()).isEqualTo(PurchaseRequestStatus.ACCEPTED);
    assertThat(request.pullDomainEvents())
        .singleElement()
        .isInstanceOf(PurchaseRequestAccepted.class);
  }

  @Test
  void aCancelledRequestCannotBeAccepted() {
    assertThat(request.cancel()).isTrue();
    assertThat(request.cancel()).isFalse();

    assertThatThrownBy(() -> request.accept(Instant.now()))
        .isInstanceOf(DomainRuleViolationException.class);
  }

  @Test
  void aRequestNeedsLines() {
    assertThatThrownBy(
            () ->
                new PurchaseRequest(
                    UUID.randomUUID(),
                    UUID.randomUUID(),
                    UUID.randomUUID(),
                    Instant.now(),
                    BigDecimal.ZERO,
                    List.of()))
        .isInstanceOf(DomainRuleViolationException.class);
  }
}
