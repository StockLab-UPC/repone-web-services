package pe.stocklab.repone.inventory.interfaces.rest;

import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.MultipartException;
import org.springframework.web.multipart.support.MissingServletRequestPartException;
import pe.stocklab.repone.shared.error.CorrelationIds;
import pe.stocklab.repone.shared.error.ErrorResponse;

/** Upload errors of the catalog import (US01), in the standard error format. */
@RestControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE)
class UploadErrorHandler {

  @ExceptionHandler(MaxUploadSizeExceededException.class)
  ResponseEntity<ErrorResponse> handleTooLarge(MaxUploadSizeExceededException exception) {
    return badRequest("FILE_TOO_LARGE", "El archivo pesa más de 5 MB");
  }

  @ExceptionHandler({MissingServletRequestPartException.class, MultipartException.class})
  ResponseEntity<ErrorResponse> handleMissingFile(Exception exception) {
    return badRequest("INVALID_CATALOG_FILE", "Adjunte el archivo del catálogo en el campo file");
  }

  private static ResponseEntity<ErrorResponse> badRequest(String code, String message) {
    return ResponseEntity.status(HttpStatus.BAD_REQUEST)
        .body(new ErrorResponse(code, message, CorrelationIds.current()));
  }
}
