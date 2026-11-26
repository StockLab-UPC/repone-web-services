package pe.stocklab.repone.replenishment.interfaces.rest.resources;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record ReceiptResource(UUID receiptId, Instant receivedAt, String status, List<Line> lines) {

  public record Line(UUID productId, int quantity) {}
}
