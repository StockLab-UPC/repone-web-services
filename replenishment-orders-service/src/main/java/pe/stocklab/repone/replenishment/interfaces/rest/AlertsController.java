package pe.stocklab.repone.replenishment.interfaces.rest;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import java.util.UUID;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import pe.stocklab.repone.replenishment.application.commandservices.AlertCommandService;
import pe.stocklab.repone.replenishment.application.queryservices.AlertQueryService;
import pe.stocklab.repone.replenishment.domain.model.aggregates.Alert;
import pe.stocklab.repone.replenishment.interfaces.rest.resources.AlertResource;
import pe.stocklab.repone.shared.error.ErrorResponse;

@RestController
@RequestMapping(
    value = "/api/v1/stores/{storeId}/alerts",
    produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Alerts", description = "Avisos de stock bajo y de productos por vencer")
public class AlertsController {

  private final AlertQueryService queryService;
  private final AlertCommandService commandService;

  public AlertsController(AlertQueryService queryService, AlertCommandService commandService) {
    this.queryService = queryService;
    this.commandService = commandService;
  }

  @GetMapping
  @Operation(
      summary = "List alerts",
      description =
          "US10 y US11. Un aviso por cada vez que un producto llega a su punto de reorden y uno "
              + "por cada lote que vence en menos de 30 días. Los más recientes primero.")
  @ApiResponse(responseCode = "200", description = "Avisos del local")
  public List<AlertResource> listAlerts(
      @PathVariable UUID storeId,
      @Parameter(description = "unread para ver solo los no leídos, all para todos")
          @RequestParam(defaultValue = "all")
          String status) {
    return queryService.list(storeId, "unread".equalsIgnoreCase(status)).stream()
        .map(
            view -> {
              Alert alert = view.alert();
              return new AlertResource(
                  alert.getId(),
                  alert.getType().name(),
                  alert.getProductId(),
                  view.productName(),
                  alert.getMessage(),
                  alert.getCreatedAt(),
                  alert.getReadAt());
            })
        .toList();
  }

  @PostMapping("/{alertId}/read")
  @Operation(summary = "Mark an alert as read")
  @ApiResponse(responseCode = "204", description = "Aviso marcado como leído")
  @ApiResponse(
      responseCode = "404",
      description = "El aviso no existe en el local",
      content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
  public ResponseEntity<Void> markRead(@PathVariable UUID storeId, @PathVariable UUID alertId) {
    commandService.markRead(storeId, alertId);
    return ResponseEntity.noContent().build();
  }
}
