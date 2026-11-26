package pe.stocklab.repone.inventory.interfaces.rest.transform;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import pe.stocklab.repone.inventory.domain.model.views.LotView;
import pe.stocklab.repone.inventory.interfaces.rest.resources.LotResource;

public final class LotResourceAssembler {

  private LotResourceAssembler() {}

  public static LotResource toResource(LotView view, LocalDate today) {
    return new LotResource(
        view.lotId(),
        view.productId(),
        view.productName(),
        view.expiresOn(),
        view.remainingQuantity(),
        ChronoUnit.DAYS.between(today, view.expiresOn()));
  }
}
