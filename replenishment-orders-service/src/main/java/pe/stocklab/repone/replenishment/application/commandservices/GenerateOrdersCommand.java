package pe.stocklab.repone.replenishment.application.commandservices;

import java.util.List;
import java.util.UUID;

/** US13: the approved replenishment list. */
public record GenerateOrdersCommand(UUID storeId, List<Line> lines) {

  public record Line(UUID productId, int quantity) {}
}
