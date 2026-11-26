package pe.stocklab.repone.inventory.interfaces.rest;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.time.LocalDate;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import pe.stocklab.repone.inventory.application.commandservices.RegisterLotCommand;
import pe.stocklab.repone.inventory.application.commandservices.RegisterLotCommandService;
import pe.stocklab.repone.inventory.application.queryservices.LotQueryService;
import pe.stocklab.repone.inventory.interfaces.rest.resources.LotResource;
import pe.stocklab.repone.inventory.interfaces.rest.resources.RegisterLotResource;
import pe.stocklab.repone.inventory.interfaces.rest.transform.LotResourceAssembler;
import pe.stocklab.repone.shared.error.ErrorResponse;

@RestController
@RequestMapping(value = "/api/v1/stores/{storeId}", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Lots", description = "Lotes y fechas de vencimiento")
public class LotsController {

  private final RegisterLotCommandService registerLotCommandService;
  private final LotQueryService lotQueryService;

  public LotsController(
      RegisterLotCommandService registerLotCommandService, LotQueryService lotQueryService) {
    this.registerLotCommandService = registerLotCommandService;
    this.lotQueryService = lotQueryService;
  }

  @PostMapping(value = "/products/{productId}/lots", consumes = MediaType.APPLICATION_JSON_VALUE)
  @Operation(
      summary = "Register a lot",
      description =
          "US11. Registra la fecha de vencimiento de unidades que ya están en stock. Las ventas"
              + " descuentan primero del lote que vence antes.")
  @ApiResponse(responseCode = "201", description = "Lote registrado")
  @ApiResponse(
      responseCode = "404",
      description = "El producto no existe en el local",
      content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
  @ApiResponse(
      responseCode = "409",
      description = "El lote tiene más unidades que el stock sin fecha registrada",
      content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
  public ResponseEntity<LotResource> registerLot(
      @PathVariable UUID storeId,
      @PathVariable UUID productId,
      @Valid @RequestBody RegisterLotResource resource) {
    var lot =
        registerLotCommandService.handle(
            new RegisterLotCommand(storeId, productId, resource.expiresOn(), resource.quantity()));
    return ResponseEntity.status(HttpStatus.CREATED)
        .body(LotResourceAssembler.toResource(lot, lotQueryService.today()));
  }

  @GetMapping("/lots")
  @Operation(
      summary = "List lots about to expire",
      description =
          "US11. Lotes con unidades que vencen dentro de los próximos días (30 por defecto),"
              + " ordenados por fecha de vencimiento.")
  @ApiResponse(responseCode = "200", description = "Lotes por vencer")
  public List<LotResource> listExpiringLots(
      @PathVariable UUID storeId,
      @Parameter(description = "Días hacia adelante, entre 0 y 365")
          @RequestParam(defaultValue = "30")
          int expiringWithinDays) {
    LocalDate today = lotQueryService.today();
    return lotQueryService.findExpiring(storeId, expiringWithinDays).stream()
        .map(lot -> LotResourceAssembler.toResource(lot, today))
        .toList();
  }
}
