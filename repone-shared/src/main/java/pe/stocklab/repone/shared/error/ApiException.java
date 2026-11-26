package pe.stocklab.repone.shared.error;

import org.springframework.http.HttpStatus;

/** Base class for errors that are translated to an HTTP status and an {@link ErrorResponse}. */
public abstract class ApiException extends RuntimeException {

  private final HttpStatus status;
  private final String code;

  protected ApiException(HttpStatus status, String code, String message) {
    super(message);
    this.status = status;
    this.code = code;
  }

  public HttpStatus getStatus() {
    return status;
  }

  public String getCode() {
    return code;
  }
}
