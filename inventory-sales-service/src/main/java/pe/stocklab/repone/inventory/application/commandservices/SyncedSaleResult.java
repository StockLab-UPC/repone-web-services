package pe.stocklab.repone.inventory.application.commandservices;

import java.math.BigDecimal;
import java.util.UUID;
import pe.stocklab.repone.inventory.domain.model.aggregates.Sale;

/**
 * Outcome of one offline sale: SYNCED (new or already registered), CONFLICT (not enough stock) or
 * REJECTED (invalid data or a product of another store).
 */
public record SyncedSaleResult(
    UUID clientSaleId, UUID saleId, String status, BigDecimal total, String code, String message) {

  public static SyncedSaleResult synced(Sale sale) {
    return new SyncedSaleResult(
        sale.getClientSaleId(), sale.getId(), "SYNCED", sale.total(), null, null);
  }

  public static SyncedSaleResult conflict(UUID clientSaleId, String code, String message) {
    return new SyncedSaleResult(clientSaleId, null, "CONFLICT", null, code, message);
  }

  public static SyncedSaleResult rejected(UUID clientSaleId, String code, String message) {
    return new SyncedSaleResult(clientSaleId, null, "REJECTED", null, code, message);
  }
}
