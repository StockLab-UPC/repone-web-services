package pe.stocklab.repone.shared.security;

/** Raised when an access token is missing, malformed, tampered or expired. */
public class InvalidTokenException extends RuntimeException {

  public InvalidTokenException(String message, Throwable cause) {
    super(message, cause);
  }
}
