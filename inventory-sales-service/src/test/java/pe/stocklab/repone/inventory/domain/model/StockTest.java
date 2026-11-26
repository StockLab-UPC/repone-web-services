package pe.stocklab.repone.inventory.domain.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import pe.stocklab.repone.inventory.domain.exceptions.InsufficientStockException;
import pe.stocklab.repone.inventory.domain.model.entities.Stock;
import pe.stocklab.repone.shared.domain.DomainRuleViolationException;

class StockTest {

  @Test
  void decreasesTheSoldUnits() {
    Stock stock = new Stock(UUID.randomUUID(), 10, 3);

    stock.decrease(2);

    assertThat(stock.getQuantity()).isEqualTo(8);
  }

  @Test
  void keepsTheQuantityWhenThereIsNotEnoughStock() {
    Stock stock = new Stock(UUID.randomUUID(), 1, 0);

    assertThatThrownBy(() -> stock.decrease(3)).isInstanceOf(InsufficientStockException.class);
    assertThat(stock.getQuantity()).isEqualTo(1);
  }

  @Test
  void isLowWhenTheQuantityReachesTheReorderPoint() {
    Stock stock = new Stock(UUID.randomUUID(), 7, 6);
    assertThat(stock.isLow()).isFalse();

    stock.decrease(1);

    assertThat(stock.isLow()).isTrue();
  }

  @Test
  void rejectsNegativeInitialStock() {
    assertThatThrownBy(() -> new Stock(UUID.randomUUID(), -1, 0))
        .isInstanceOf(DomainRuleViolationException.class);
  }
}
