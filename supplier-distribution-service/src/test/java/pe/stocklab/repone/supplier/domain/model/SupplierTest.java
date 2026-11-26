package pe.stocklab.repone.supplier.domain.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import pe.stocklab.repone.shared.domain.DomainRuleViolationException;
import pe.stocklab.repone.supplier.domain.model.aggregates.Supplier;

class SupplierTest {

  private static final UUID STORE_ID = UUID.fromString("00000000-0000-4000-8000-000000000101");

  @Test
  void keepsOnlyTheDigitsOfThePhoneForWhatsApp() {
    Supplier supplier =
        Supplier.ofStore(STORE_ID, " Mayorista Don Pepe ", "José", "+51 912 345 678");

    assertThat(supplier.getName()).isEqualTo("Mayorista Don Pepe");
    assertThat(supplier.getPhone()).isEqualTo("51912345678");
    assertThat(supplier.isRegistered()).isFalse();
    assertThat(supplier.getOwnerStoreId()).isEqualTo(STORE_ID);
  }

  @Test
  void requiresAName() {
    assertThatThrownBy(() -> Supplier.ofStore(STORE_ID, " ", null, null))
        .isInstanceOf(DomainRuleViolationException.class);
  }
}
