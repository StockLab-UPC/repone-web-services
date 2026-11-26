package pe.stocklab.repone.supplier.interfaces.rest;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import java.util.UUID;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import pe.stocklab.repone.shared.error.ErrorResponse;
import pe.stocklab.repone.supplier.application.commandservices.AcceptPurchaseRequestCommandService;
import pe.stocklab.repone.supplier.application.queryservices.PurchaseRequestQueryService;
import pe.stocklab.repone.supplier.domain.model.valueobjects.PurchaseRequestStatus;
import pe.stocklab.repone.supplier.interfaces.rest.resources.PurchaseRequestResource;
import pe.stocklab.repone.supplier.interfaces.rest.transform.PurchaseRequestResourceAssembler;

@RestController
@RequestMapping(
    value = "/api/v1/suppliers/{supplierId}/purchase-requests",
    produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Purchase requests", description = "Pedidos que las bodegas envían a la distribuidora")
public class PurchaseRequestsController {

  private final PurchaseRequestQueryService purchaseRequestQueryService;
  private final AcceptPurchaseRequestCommandService acceptPurchaseRequestCommandService;

  public PurchaseRequestsController(
      PurchaseRequestQueryService purchaseRequestQueryService,
      AcceptPurchaseRequestCommandService acceptPurchaseRequestCommandService) {
    this.purchaseRequestQueryService = purchaseRequestQueryService;
    this.acceptPurchaseRequestCommandService = acceptPurchaseRequestCommandService;
  }

  @GetMapping
  @Operation(
      summary = "List purchase requests",
      description =
          "US18. Pedidos de los locales de la cartera, del más reciente al más antiguo, con sus "
              + "productos y cantidades.")
  @ApiResponse(responseCode = "200", description = "Pedidos recibidos")
  @ApiResponse(
      responseCode = "404",
      description = "La distribuidora no existe o el usuario no trabaja en ella",
      content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
  public List<PurchaseRequestResource> listPurchaseRequests(
      @PathVariable UUID supplierId,
      @Parameter(description = "PENDING, ACCEPTED o CANCELLED; sin valor devuelve todos")
          @RequestParam(required = false)
          PurchaseRequestStatus status) {
    return purchaseRequestQueryService.list(supplierId, status).stream()
        .map(PurchaseRequestResourceAssembler::toResource)
        .toList();
  }

  @PostMapping("/{orderId}/acceptance")
  @Operation(
      summary = "Accept a purchase request",
      description =
          "US18. Confirma el pedido; la bodega lo ve como aceptado. Aceptarlo otra vez devuelve el "
              + "mismo resultado.")
  @ApiResponse(responseCode = "200", description = "Pedido aceptado")
  @ApiResponse(
      responseCode = "404",
      description = "El pedido no existe en el panel de la distribuidora",
      content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
  @ApiResponse(
      responseCode = "409",
      description = "La bodega canceló el pedido",
      content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
  public PurchaseRequestResource acceptPurchaseRequest(
      @PathVariable UUID supplierId, @PathVariable UUID orderId) {
    var request = acceptPurchaseRequestCommandService.handle(supplierId, orderId);
    return PurchaseRequestResourceAssembler.toResource(
        purchaseRequestQueryService.describe(request));
  }
}
