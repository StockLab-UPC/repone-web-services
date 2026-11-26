package pe.stocklab.repone.supplier.interfaces.rest;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pe.stocklab.repone.shared.error.ErrorResponse;
import pe.stocklab.repone.supplier.application.commandservices.RegisterSupplierCommandService;
import pe.stocklab.repone.supplier.application.queryservices.SupplierQueryService;
import pe.stocklab.repone.supplier.interfaces.rest.resources.DirectorySupplierResource;
import pe.stocklab.repone.supplier.interfaces.rest.resources.RegisterSupplierResource;
import pe.stocklab.repone.supplier.interfaces.rest.resources.SupplierResource;
import pe.stocklab.repone.supplier.interfaces.rest.transform.SupplierResourceAssembler;

@RestController
@RequestMapping(value = "/api/v1/stores/{storeId}", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Suppliers", description = "Proveedores del local")
public class StoreSuppliersController {

  private final RegisterSupplierCommandService registerSupplierCommandService;
  private final SupplierQueryService supplierQueryService;

  public StoreSuppliersController(
      RegisterSupplierCommandService registerSupplierCommandService,
      SupplierQueryService supplierQueryService) {
    this.registerSupplierCommandService = registerSupplierCommandService;
    this.supplierQueryService = supplierQueryService;
  }

  @PostMapping(value = "/suppliers", consumes = MediaType.APPLICATION_JSON_VALUE)
  @Operation(
      summary = "Register or link a supplier",
      description =
          "US12. Con name, contact y phone registra un proveedor propio del local que no está en "
              + "Repone (los pedidos le llegan por WhatsApp). Con platformSupplierId vincula a una "
              + "distribuidora registrada y la autoriza a recibir los pedidos del local.")
  @ApiResponse(responseCode = "201", description = "Proveedor vinculado al local")
  @ApiResponse(
      responseCode = "400",
      description = "Falta el nombre o el teléfono no es válido",
      content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
  @ApiResponse(
      responseCode = "404",
      description = "El local o la distribuidora no existen para el usuario",
      content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
  @ApiResponse(
      responseCode = "409",
      description = "El proveedor ya está vinculado al local",
      content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
  public ResponseEntity<SupplierResource> registerSupplier(
      @PathVariable UUID storeId, @Valid @RequestBody RegisterSupplierResource resource) {
    var supplier =
        registerSupplierCommandService.handle(
            SupplierResourceAssembler.toCommand(storeId, resource));
    return ResponseEntity.status(HttpStatus.CREATED)
        .body(SupplierResourceAssembler.toResource(supplier));
  }

  @GetMapping("/suppliers")
  @Operation(summary = "List the suppliers of the store", description = "US12.")
  @ApiResponse(responseCode = "200", description = "Proveedores del local")
  @ApiResponse(
      responseCode = "404",
      description = "El local no existe o el usuario no pertenece a él",
      content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
  public List<SupplierResource> listSuppliers(@PathVariable UUID storeId) {
    return supplierQueryService.suppliersOfStore(storeId).stream()
        .map(SupplierResourceAssembler::toResource)
        .toList();
  }

  @GetMapping("/supplier-directory")
  @Operation(
      summary = "List distributors registered on Repone",
      description = "US12. Distribuidoras de la plataforma que el local todavía no vinculó.")
  @ApiResponse(responseCode = "200", description = "Distribuidoras disponibles")
  @ApiResponse(
      responseCode = "404",
      description = "El local no existe o el usuario no pertenece a él",
      content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
  public List<DirectorySupplierResource> listDirectory(@PathVariable UUID storeId) {
    return supplierQueryService.directory(storeId).stream()
        .map(SupplierResourceAssembler::toDirectoryResource)
        .toList();
  }
}
