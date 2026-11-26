package pe.stocklab.repone.shared.error;

import org.springframework.http.HttpStatus;

/** Raised when a resource does not exist or belongs to another store. */
public class ResourceNotFoundException extends ApiException {

  public ResourceNotFoundException(String code, String message) {
    super(HttpStatus.NOT_FOUND, code, message);
  }
}
