package pe.stocklab.repone.inventory.application.commandservices;

import java.util.List;
import org.springframework.stereotype.Service;
import pe.stocklab.repone.shared.domain.DomainRuleViolationException;
import pe.stocklab.repone.shared.error.ApiException;

/**
 * US04, second criterion (QA02): receives the queue of sales that the app registered without
 * internet. Each sale runs in its own transaction, so one sale without stock does not block the
 * others; it stays in conflict for the store owner to review.
 */
@Service
public class SyncSalesCommandService {

  public static final int MAX_SALES_PER_SYNC = 100;

  private final RegisterSaleHandler registerSaleHandler;

  public SyncSalesCommandService(RegisterSaleHandler registerSaleHandler) {
    this.registerSaleHandler = registerSaleHandler;
  }

  public List<SyncedSaleResult> handle(List<RegisterSaleCommand> commands) {
    return commands.stream().map(this::syncOne).toList();
  }

  private SyncedSaleResult syncOne(RegisterSaleCommand command) {
    try {
      SaleRegistrationResult result = registerSaleHandler.handle(command);
      return SyncedSaleResult.synced(result.sale());
    } catch (ApiException e) {
      return e.getStatus().value() == 409
          ? SyncedSaleResult.conflict(command.clientSaleId(), e.getCode(), e.getMessage())
          : SyncedSaleResult.rejected(command.clientSaleId(), e.getCode(), e.getMessage());
    } catch (DomainRuleViolationException e) {
      return SyncedSaleResult.rejected(command.clientSaleId(), "VALIDATION_ERROR", e.getMessage());
    }
  }
}
