package pe.stocklab.repone.supplier.interfaces.rest;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import java.util.UUID;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pe.stocklab.repone.shared.error.ErrorResponse;
import pe.stocklab.repone.supplier.application.queryservices.SupplierQueryService;
import pe.stocklab.repone.supplier.interfaces.rest.resources.PortfolioStoreResource;
import pe.stocklab.repone.supplier.interfaces.rest.resources.SupplierProfileResource;
import pe.stocklab.repone.supplier.interfaces.rest.transform.SupplierResourceAssembler;

@RestController
@RequestMapping(
    value = "/api/v1/suppliers/{supplierId}",
    produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Distributor portal", description = "Datos de la distribuidora y su cartera")
public class SupplierPortalController {

  private final SupplierQueryService supplierQueryService;

  public SupplierPortalController(SupplierQueryService supplierQueryService) {
    this.supplierQueryService = supplierQueryService;
  }

  @GetMapping
  @Operation(summary = "Get the distributor", description = "Perfil de la distribuidora.")
  @ApiResponse(responseCode = "200", description = "Distribuidora")
  @ApiResponse(
      responseCode = "404",
      description = "La distribuidora no existe o el usuario no trabaja en ella",
      content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
  public SupplierProfileResource getSupplier(@PathVariable UUID supplierId) {
    return SupplierResourceAssembler.toProfileResource(supplierQueryService.profile(supplierId));
  }

  @GetMapping("/stores")
  @Operation(
      summary = "List the stores of the portfolio",
      description = "Locales que autorizaron a la distribuidora a ver sus pedidos y su rotación.")
  @ApiResponse(responseCode = "200", description = "Locales de la cartera")
  @ApiResponse(
      responseCode = "404",
      description = "La distribuidora no existe o el usuario no trabaja en ella",
      content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
  public List<PortfolioStoreResource> listStores(@PathVariable UUID supplierId) {
    return supplierQueryService.portfolio(supplierId).stream()
        .map(SupplierResourceAssembler::toPortfolioResource)
        .toList();
  }
}
