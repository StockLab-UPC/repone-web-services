package pe.stocklab.repone.inventory.application.importing;

import org.springframework.http.HttpStatus;
import pe.stocklab.repone.shared.error.ApiException;

/** The uploaded file is not a catalog the service can read. Nothing is imported. */
public class InvalidCatalogFileException extends ApiException {

  public InvalidCatalogFileException(String message) {
    super(HttpStatus.BAD_REQUEST, "INVALID_CATALOG_FILE", message);
  }
}
