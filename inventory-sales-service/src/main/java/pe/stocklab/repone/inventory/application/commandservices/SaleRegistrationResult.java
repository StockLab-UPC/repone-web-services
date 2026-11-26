package pe.stocklab.repone.inventory.application.commandservices;

import pe.stocklab.repone.inventory.domain.model.aggregates.Sale;

/**
 * @param replayed true when the clientSaleId was already registered and the original confirmation
 *     is returned without touching the stock again
 */
public record SaleRegistrationResult(Sale sale, boolean replayed) {

  public static SaleRegistrationResult created(Sale sale) {
    return new SaleRegistrationResult(sale, false);
  }

  public static SaleRegistrationResult replayed(Sale sale) {
    return new SaleRegistrationResult(sale, true);
  }
}
