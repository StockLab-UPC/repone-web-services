package pe.stocklab.repone.inventory.interfaces.rest;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Parameter;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.UUID;
import org.springframework.format.annotation.DateTimeFormat;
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
import pe.stocklab.repone.inventory.application.commandservices.RegisterSaleHandler;
import pe.stocklab.repone.inventory.application.commandservices.SyncSalesCommandService;
import pe.stocklab.repone.inventory.application.queryservices.SalesSummaryQueryService;
import pe.stocklab.repone.inventory.interfaces.rest.resources.RegisterSaleResource;
import pe.stocklab.repone.inventory.interfaces.rest.resources.SaleResource;
import pe.stocklab.repone.inventory.interfaces.rest.resources.SalesSummaryResource;
import pe.stocklab.repone.inventory.interfaces.rest.resources.SyncSalesResource;
import pe.stocklab.repone.inventory.interfaces.rest.resources.SyncSalesResultResource;
import pe.stocklab.repone.inventory.interfaces.rest.transform.SaleResourceAssembler;
import pe.stocklab.repone.shared.error.ErrorResponse;

@RestController
@RequestMapping(value = "/api/v1/stores/{storeId}/sales", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Sales", description = "Registro de ventas del local")
public class SalesController {

  private final RegisterSaleHandler registerSaleHandler;
  private final SyncSalesCommandService syncSalesCommandService;
  private final SalesSummaryQueryService salesSummaryQueryService;

  public SalesController(
      RegisterSaleHandler registerSaleHandler,
      SyncSalesCommandService syncSalesCommandService,
      SalesSummaryQueryService salesSummaryQueryService) {
    this.registerSaleHandler = registerSaleHandler;
    this.syncSalesCommandService = syncSalesCommandService;
    this.salesSummaryQueryService = salesSummaryQueryService;
  }

  @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
  @Operation(
      summary = "Register a sale",
      description =
          "US04. Guarda la venta y descuenta el stock en una sola transacción. Si el clientSaleId "
              + "ya fue registrado devuelve la confirmación original sin descontar otra vez.")
  @ApiResponse(responseCode = "201", description = "Venta registrada")
  @ApiResponse(responseCode = "200", description = "Reintento: confirmación original de la venta")
  @ApiResponse(
      responseCode = "404",
      description = "El local o alguno de los productos no existe para el usuario",
      content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
  @ApiResponse(
      responseCode = "409",
      description = "No hay stock suficiente; no se guarda nada",
      content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
  public ResponseEntity<SaleResource> registerSale(
      @PathVariable UUID storeId, @Valid @RequestBody RegisterSaleResource resource) {
    var result = registerSaleHandler.handle(SaleResourceAssembler.toCommand(storeId, resource));
    HttpStatus status = result.replayed() ? HttpStatus.OK : HttpStatus.CREATED;
    return ResponseEntity.status(status).body(SaleResourceAssembler.toResource(result.sale()));
  }

  @PostMapping(value = "/sync", consumes = MediaType.APPLICATION_JSON_VALUE)
  @Operation(
      summary = "Sync offline sales",
      description =
          "US04 y QA02. Recibe hasta 100 ventas que la app guardó sin internet, en el orden en que "
              + "se registraron. Cada venta se procesa en su propia transacción: SYNCED si quedó "
              + "registrada (o ya lo estaba), CONFLICT si no hay stock suficiente y REJECTED si los "
              + "datos no son válidos. Ninguna venta se descarta en silencio.")
  @ApiResponse(responseCode = "200", description = "Resultado de cada venta")
  @ApiResponse(
      responseCode = "400",
      description = "Lote vacío o con más de 100 ventas",
      content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
  public SyncSalesResultResource syncSales(
      @PathVariable UUID storeId, @Valid @RequestBody SyncSalesResource resource) {
    var commands =
        resource.sales().stream()
            .map(sale -> SaleResourceAssembler.toOfflineCommand(storeId, sale))
            .toList();
    return SaleResourceAssembler.toSyncResource(syncSalesCommandService.handle(commands));
  }

  @GetMapping("/summary")
  @Operation(
      summary = "Summary of the day",
      description =
          "US06. Total vendido, cantidad de ventas y unidades de un día (hora de Lima). Sin date"
              + " devuelve el día de hoy.")
  @ApiResponse(responseCode = "200", description = "Resumen del día")
  public SalesSummaryResource summarize(
      @PathVariable UUID storeId,
      @Parameter(description = "Fecha en formato YYYY-MM-DD")
          @RequestParam(required = false)
          @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
          LocalDate date) {
    LocalDate day = date == null ? salesSummaryQueryService.today() : date;
    var summary = salesSummaryQueryService.summarize(storeId, day);
    return new SalesSummaryResource(
        day, summary.salesCount(), summary.unitsSold(), summary.total());
  }
}
