package pe.stocklab.repone.inventory.domain.exceptions;

import java.util.UUID;

/** A sale asks for more units than the stock has. The whole sale must be rejected. */
public class InsufficientStockException extends RuntimeException {

  private final UUID productId;
  private final int available;
  private final int requested;

  public InsufficientStockException(UUID productId, int available, int requested) {
    super("Product %s has %d units and the sale needs %d".formatted(productId, available, requested));
    this.productId = productId;
    this.available = available;
    this.requested = requested;
  }

  public UUID getProductId() {
    return productId;
  }

  public int getAvailable() {
    return available;
  }

  public int getRequested() {
    return requested;
  }
}
