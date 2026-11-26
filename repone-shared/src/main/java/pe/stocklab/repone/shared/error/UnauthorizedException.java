package pe.stocklab.repone.shared.error;

import org.springframework.http.HttpStatus;

/** Raised when the credentials or the access token are not valid. */
public class UnauthorizedException extends ApiException {

  public UnauthorizedException(String code, String message) {
    super(HttpStatus.UNAUTHORIZED, code, message);
  }
}
