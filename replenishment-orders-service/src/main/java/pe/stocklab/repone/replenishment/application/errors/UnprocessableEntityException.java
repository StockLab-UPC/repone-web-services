package pe.stocklab.repone.replenishment.application.errors;

import org.springframework.http.HttpStatus;
import pe.stocklab.repone.shared.error.ApiException;

/** Raised when a well formed request cannot be processed yet, such as products without supplier. */
public class UnprocessableEntityException extends ApiException {

  public UnprocessableEntityException(String code, String message) {
    super(HttpStatus.UNPROCESSABLE_ENTITY, code, message);
  }
}
