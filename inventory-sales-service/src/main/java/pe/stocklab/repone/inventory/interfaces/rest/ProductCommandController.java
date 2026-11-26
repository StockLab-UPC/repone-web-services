package pe.stocklab.repone.inventory.interfaces.rest;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.UUID;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pe.stocklab.repone.inventory.application.commandservices.AssignProductSupplierCommandService;
import pe.stocklab.repone.inventory.application.commandservices.RegisterProductCommandService;
import pe.stocklab.repone.inventory.interfaces.rest.resources.AssignSupplierResource;
import pe.stocklab.repone.inventory.interfaces.rest.resources.ProductResource;
import pe.stocklab.repone.inventory.interfaces.rest.resources.RegisterProductResource;
import pe.stocklab.repone.inventory.interfaces.rest.transform.ProductResourceAssembler;
import pe.stocklab.repone.shared.error.ErrorResponse;

@RestController
@RequestMapping(
    value = "/api/v1/stores/{storeId}/products",
    produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Products", description = "Catálogo e inventario del local")
public class ProductCommandController {

  private final RegisterProductCommandService registerProductCommandService;
  private final AssignProductSupplierCommandService assignProductSupplierCommandService;

  public ProductCommandController(
      RegisterProductCommandService registerProductCommandService,
      AssignProductSupplierCommandService assignProductSupplierCommandService) {
    this.registerProductCommandService = registerProductCommandService;
    this.assignProductSupplierCommandService = assignProductSupplierCommandService;
  }

  @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
  @Operation(
      summary = "Register a product",
      description = "US02. Crea el producto con su stock inicial y su punto de reorden.")
  @ApiResponse(responseCode = "201", description = "Producto creado")
  @ApiResponse(
      responseCode = "404",
      description = "El local no existe o el usuario no pertenece a él",
      content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
  @ApiResponse(
      responseCode = "409",
      description = "Ya existe un producto con ese sku en el local",
      content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
  public ResponseEntity<ProductResource> registerProduct(
      @PathVariable UUID storeId, @Valid @RequestBody RegisterProductResource resource) {
    var product =
        registerProductCommandService.handle(ProductResourceAssembler.toCommand(storeId, resource));
    URI location = URI.create("/api/v1/stores/%s/products/%s".formatted(storeId, product.id()));
    return ResponseEntity.created(location).body(ProductResourceAssembler.toResource(product));
  }

  @PutMapping(value = "/{productId}/supplier", consumes = MediaType.APPLICATION_JSON_VALUE)
  @Operation(
      summary = "Assign the supplier of a product",
      description =
          "US13. Indica qué proveedor trae el producto, para armar un pedido por proveedor. El"
              + " proveedor debe estar registrado en el local.")
  @ApiResponse(responseCode = "200", description = "Producto con su proveedor")
  @ApiResponse(
      responseCode = "404",
      description = "El producto o el proveedor no existen en el local",
      content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
  public ProductResource assignSupplier(
      @PathVariable UUID storeId,
      @PathVariable UUID productId,
      @Valid @RequestBody AssignSupplierResource resource) {
    return ProductResourceAssembler.toResource(
        assignProductSupplierCommandService.handle(storeId, productId, resource.supplierId()));
  }
}
