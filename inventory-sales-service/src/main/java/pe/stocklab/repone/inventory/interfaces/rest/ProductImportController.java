package pe.stocklab.repone.inventory.interfaces.rest;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.io.IOException;
import java.io.InputStream;
import java.util.UUID;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import pe.stocklab.repone.inventory.application.importing.ImportProductsCommandService;
import pe.stocklab.repone.inventory.application.importing.InvalidCatalogFileException;
import pe.stocklab.repone.inventory.interfaces.rest.resources.ImportResultResource;
import pe.stocklab.repone.shared.error.ErrorResponse;

@RestController
@RequestMapping(
    value = "/api/v1/stores/{storeId}/products/imports",
    produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Products", description = "Catálogo e inventario del local")
public class ProductImportController {

  private final ImportProductsCommandService importProductsCommandService;

  public ProductImportController(ImportProductsCommandService importProductsCommandService) {
    this.importProductsCommandService = importProductsCommandService;
  }

  @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
  @Operation(
      summary = "Import the catalog from a file",
      description =
          "US01. Recibe un Excel (.xlsx) o CSV con las columnas nombre, sku, codigo_barras, precio,"
              + " stock_inicial y punto_reorden. Crea las filas válidas y devuelve qué filas"
              + " fallaron y por qué.")
  @ApiResponse(responseCode = "200", description = "Resultado de la carga")
  @ApiResponse(
      responseCode = "400",
      description = "El archivo no se puede leer o le faltan columnas",
      content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
  public ImportResultResource importProducts(
      @PathVariable UUID storeId, @RequestPart("file") MultipartFile file) {
    if (file.isEmpty()) {
      throw new InvalidCatalogFileException("El archivo está vacío");
    }
    try (InputStream content = file.getInputStream()) {
      var result = importProductsCommandService.handle(storeId, file.getOriginalFilename(), content);
      return new ImportResultResource(
          result.processed(),
          result.created(),
          result.failed(),
          result.errors().stream()
              .map(error -> new ImportResultResource.RowErrorResource(error.row(), error.message()))
              .toList());
    } catch (IOException e) {
      throw new InvalidCatalogFileException("No pudimos leer el archivo");
    }
  }
}
