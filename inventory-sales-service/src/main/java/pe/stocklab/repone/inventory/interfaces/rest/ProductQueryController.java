package pe.stocklab.repone.inventory.interfaces.rest;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.UUID;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import pe.stocklab.repone.inventory.application.queryservices.ProductQueryService;
import pe.stocklab.repone.inventory.interfaces.rest.resources.ProductPageResource;
import pe.stocklab.repone.inventory.interfaces.rest.transform.ProductPageResourceAssembler;
import pe.stocklab.repone.shared.error.ErrorResponse;

@RestController
@RequestMapping(
    value = "/api/v1/stores/{storeId}/products",
    produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Products", description = "Catálogo e inventario del local")
public class ProductQueryController {

  private final ProductQueryService productQueryService;

  public ProductQueryController(ProductQueryService productQueryService) {
    this.productQueryService = productQueryService;
  }

  @GetMapping
  @Operation(
      summary = "List or search products",
      description =
          "US03 y US05. Devuelve los productos del local con su stock y la marca lowStock "
              + "(quantity <= reorderPoint). Con query filtra por nombre, código de barras o sku.")
  @ApiResponse(responseCode = "200", description = "Página de productos")
  @ApiResponse(
      responseCode = "404",
      description = "El local no existe o el usuario no pertenece a él",
      content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
  public ProductPageResource listProducts(
      @PathVariable UUID storeId,
      @Parameter(description = "Nombre, código de barras o sku") @RequestParam(required = false)
          String query,
      @RequestParam(defaultValue = "0") int page,
      @Parameter(description = "Entre 1 y 100") @RequestParam(defaultValue = "20") int size) {
    return ProductPageResourceAssembler.toResource(
        productQueryService.search(storeId, query, page, size));
  }
}
