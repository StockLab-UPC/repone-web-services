package pe.stocklab.repone.replenishment.interfaces.rest;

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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import pe.stocklab.repone.replenishment.application.commandservices.OrderCommandService;
import pe.stocklab.repone.replenishment.application.queryservices.OrderQueryService;
import pe.stocklab.repone.replenishment.domain.model.valueobjects.OrderStatus;
import pe.stocklab.repone.replenishment.interfaces.rest.resources.GenerateOrdersResource;
import pe.stocklab.repone.replenishment.interfaces.rest.resources.OrderResource;
import pe.stocklab.repone.replenishment.interfaces.rest.resources.OrderSummaryResource;
import pe.stocklab.repone.replenishment.interfaces.rest.resources.ReceiveOrderResource;
import pe.stocklab.repone.replenishment.interfaces.rest.resources.SendOrderResultResource;
import pe.stocklab.repone.replenishment.interfaces.rest.transform.OrderResourceAssembler;
import pe.stocklab.repone.shared.error.ErrorResponse;

@RestController
@RequestMapping(
    value = "/api/v1/stores/{storeId}/orders",
    produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Orders", description = "Órdenes de compra a proveedores")
public class OrdersController {

  private final OrderCommandService commandService;
  private final OrderQueryService queryService;

  public OrdersController(OrderCommandService commandService, OrderQueryService queryService) {
    this.commandService = commandService;
    this.queryService = queryService;
  }

  @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
  @Operation(
      summary = "Generate purchase orders",
      description =
          "US13. Con la lista aprobada arma un pedido en borrador por cada proveedor. Si algún "
              + "producto no tiene proveedor asignado responde 422 con sus nombres.")
  @ApiResponse(responseCode = "201", description = "Pedidos en borrador, uno por proveedor")
  @ApiResponse(
      responseCode = "404",
      description = "Alguno de los productos no existe en el local",
      content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
  @ApiResponse(
      responseCode = "422",
      description = "PRODUCTS_WITHOUT_SUPPLIER: hay productos sin proveedor",
      content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
  public ResponseEntity<List<OrderResource>> generateOrders(
      @PathVariable UUID storeId, @Valid @RequestBody GenerateOrdersResource resource) {
    var orders = commandService.generate(OrderResourceAssembler.toCommand(storeId, resource));
    return ResponseEntity.status(HttpStatus.CREATED)
        .body(orders.stream().map(OrderResourceAssembler::toResource).toList());
  }

  @GetMapping
  @Operation(
      summary = "List the orders",
      description =
          "US15. Fecha, proveedor, monto y estado de cada pedido, los más nuevos primero.")
  @ApiResponse(responseCode = "200", description = "Historial de pedidos")
  public List<OrderSummaryResource> listOrders(
      @PathVariable UUID storeId, @RequestParam(required = false) OrderStatus status) {
    return queryService.list(storeId, status).stream()
        .map(OrderResourceAssembler::toSummary)
        .toList();
  }

  @GetMapping("/{orderId}")
  @Operation(
      summary = "Get an order",
      description = "US15 y US16. Líneas, saldo pendiente y recepciones.")
  @ApiResponse(responseCode = "200", description = "Pedido")
  @ApiResponse(
      responseCode = "404",
      description = "El pedido no existe en el local",
      content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
  public OrderResource getOrder(@PathVariable UUID storeId, @PathVariable UUID orderId) {
    return OrderResourceAssembler.toResource(queryService.get(storeId, orderId));
  }

  @PostMapping("/{orderId}/sending")
  @Operation(
      summary = "Send an order",
      description =
          "US14. Si el proveedor está en la plataforma el pedido llega a su panel (PLATFORM). Si "
              + "no, devuelve un enlace de WhatsApp con el pedido escrito (WHATSAPP).")
  @ApiResponse(responseCode = "200", description = "Pedido enviado y canal usado")
  @ApiResponse(
      responseCode = "409",
      description = "ORDER_NOT_SENDABLE: el pedido fue cancelado o ya llegó",
      content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
  public SendOrderResultResource sendOrder(
      @PathVariable UUID storeId, @PathVariable UUID orderId) {
    return OrderResourceAssembler.toResource(commandService.send(storeId, orderId));
  }

  @PostMapping(value = "/{orderId}/receipts", consumes = MediaType.APPLICATION_JSON_VALUE)
  @Operation(
      summary = "Receive goods",
      description =
          "US16. Registra lo que llegó; si llegó menos queda el saldo pendiente. El receiptId lo "
              + "genera el cliente, así un reintento no suma el stock dos veces.")
  @ApiResponse(responseCode = "201", description = "Recepción registrada; pendiente de confirmación de inventario")
  @ApiResponse(responseCode = "200", description = "Reintento: la recepción ya estaba registrada")
  @ApiResponse(
      responseCode = "409",
      description = "RECEIPT_EXCEEDS_PENDING, RECEIPT_PENDING u ORDER_NOT_RECEIVABLE",
      content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
  public ResponseEntity<OrderResource> receiveOrder(
      @PathVariable UUID storeId,
      @PathVariable UUID orderId,
      @Valid @RequestBody ReceiveOrderResource resource) {
    var result =
        commandService.receive(OrderResourceAssembler.toCommand(storeId, orderId, resource));
    HttpStatus status = result.replayed() ? HttpStatus.OK : HttpStatus.CREATED;
    return ResponseEntity.status(status).body(OrderResourceAssembler.toResource(result.order()));
  }

  @PostMapping("/{orderId}/cancellation")
  @Operation(
      summary = "Cancel an order",
      description =
          "Solo mientras no se haya recibido mercadería; avisa al proveedor si ya se envió.")
  @ApiResponse(responseCode = "200", description = "Pedido cancelado")
  @ApiResponse(
      responseCode = "409",
      description = "ORDER_NOT_CANCELLABLE",
      content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
  public OrderResource cancelOrder(@PathVariable UUID storeId, @PathVariable UUID orderId) {
    return OrderResourceAssembler.toResource(commandService.cancel(storeId, orderId));
  }
}
