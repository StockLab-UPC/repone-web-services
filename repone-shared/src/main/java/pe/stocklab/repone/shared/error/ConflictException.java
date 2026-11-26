package pe.stocklab.repone.shared.error;

import org.springframework.http.HttpStatus;

/** Raised when a request conflicts with the current state, such as a duplicated sku or missing stock. */
public class ConflictException extends ApiException {

  public ConflictException(String code, String message) {
    super(HttpStatus.CONFLICT, code, message);
  }
}
