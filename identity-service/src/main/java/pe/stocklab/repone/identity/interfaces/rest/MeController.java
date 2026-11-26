package pe.stocklab.repone.identity.interfaces.rest;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pe.stocklab.repone.identity.application.queryservices.StoreQueryService;
import pe.stocklab.repone.identity.application.queryservices.SupplierQueryService;
import pe.stocklab.repone.identity.interfaces.rest.resources.StoreResource;
import pe.stocklab.repone.identity.interfaces.rest.resources.SupplierResource;
import pe.stocklab.repone.identity.interfaces.rest.transform.StoreResourceAssembler;
import pe.stocklab.repone.identity.interfaces.rest.transform.SupplierResourceAssembler;
import pe.stocklab.repone.shared.error.ErrorResponse;
import pe.stocklab.repone.shared.security.CurrentUser;

@RestController
@RequestMapping(value = "/api/v1/me", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Me", description = "Datos del usuario que inició sesión")
public class MeController {

  private final StoreQueryService storeQueryService;
  private final SupplierQueryService supplierQueryService;

  public MeController(
      StoreQueryService storeQueryService, SupplierQueryService supplierQueryService) {
    this.storeQueryService = storeQueryService;
    this.supplierQueryService = supplierQueryService;
  }

  @GetMapping("/stores")
  @Operation(
      summary = "List my stores",
      description = "Devuelve los locales donde el usuario tiene una membresía activa y su rol en cada uno.")
  @ApiResponse(responseCode = "200", description = "Locales del usuario")
  @ApiResponse(
      responseCode = "401",
      description = "Token ausente o vencido",
      content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
  public List<StoreResource> listMyStores() {
    return storeQueryService.findStoresOfUser(CurrentUser.get().userId()).stream()
        .map(StoreResourceAssembler::toResource)
        .toList();
  }

  @GetMapping("/suppliers")
  @Operation(
      summary = "List my suppliers",
      description =
          "Devuelve las distribuidoras para las que trabaja el usuario. Habilita el panel del"
              + " proveedor (US17, US18).")
  @ApiResponse(responseCode = "200", description = "Distribuidoras del usuario")
  @ApiResponse(
      responseCode = "401",
      description = "Token ausente o vencido",
      content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
  public List<SupplierResource> listMySuppliers() {
    return supplierQueryService.findSuppliersOfUser(CurrentUser.get().userId()).stream()
        .map(SupplierResourceAssembler::toResource)
        .toList();
  }
}
