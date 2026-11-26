package pe.stocklab.repone.inventory.application.commandservices;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import pe.stocklab.repone.inventory.domain.model.valueobjects.SaleLine;

/**
 * @param offline true when the sale was registered without internet and arrives through the sync
 *     endpoint, so the sale keeps the moment it reached the server in synced_at
 */
public record RegisterSaleCommand(
    UUID storeId,
    UUID clientSaleId,
    UUID deviceId,
    Instant soldAt,
    List<SaleLine> lines,
    boolean offline) {

  public RegisterSaleCommand(
      UUID storeId, UUID clientSaleId, UUID deviceId, Instant soldAt, List<SaleLine> lines) {
    this(storeId, clientSaleId, deviceId, soldAt, lines, false);
  }
}
