package pe.stocklab.repone.replenishment.domain.exceptions;

/** Raised when an order cannot do what was asked in its current state. */
public class InvalidOrderOperationException extends RuntimeException {

  private final String code;

  public InvalidOrderOperationException(String code, String message) {
    super(message);
    this.code = code;
  }

  public String getCode() {
    return code;
  }
}
