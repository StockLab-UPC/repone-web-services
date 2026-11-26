package pe.stocklab.repone.replenishment.interfaces.rest;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pe.stocklab.repone.replenishment.application.commandservices.StoreSettingsCommandService;
import pe.stocklab.repone.replenishment.application.queryservices.StoreSettingsQueryService;
import pe.stocklab.repone.replenishment.domain.model.entities.StoreSettings;
import pe.stocklab.repone.replenishment.interfaces.rest.resources.ReplenishmentSettingsResource;
import pe.stocklab.repone.replenishment.interfaces.rest.resources.UpdateSettingsResource;
import pe.stocklab.repone.shared.error.ErrorResponse;

@RestController
@RequestMapping(
    value = "/api/v1/stores/{storeId}/replenishment-settings",
    produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Replenishment settings", description = "Cobertura y stock de seguridad del local")
public class ReplenishmentSettingsController {

  private final StoreSettingsQueryService queryService;
  private final StoreSettingsCommandService commandService;

  public ReplenishmentSettingsController(
      StoreSettingsQueryService queryService, StoreSettingsCommandService commandService) {
    this.queryService = queryService;
    this.commandService = commandService;
  }

  @GetMapping
  @Operation(
      summary = "Get the replenishment settings",
      description =
          "Por defecto: cobertura de 7 días, 1.5 días de seguridad y FOUR_WEEK_AVERAGE.")
  @ApiResponse(responseCode = "200", description = "Configuración del local")
  public ReplenishmentSettingsResource getSettings(@PathVariable UUID storeId) {
    return toResource(queryService.get(storeId));
  }

  @PutMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
  @Operation(
      summary = "Change the replenishment settings",
      description = "Cambia la cobertura, el stock de seguridad o la política (patrón Strategy).")
  @ApiResponse(responseCode = "200", description = "Configuración guardada")
  @ApiResponse(
      responseCode = "400",
      description = "Valores fuera de rango o política inexistente",
      content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
  public ReplenishmentSettingsResource updateSettings(
      @PathVariable UUID storeId, @Valid @RequestBody UpdateSettingsResource resource) {
    return toResource(
        commandService.update(
            storeId, resource.coverageDays(), resource.safetyDays(), resource.policy()));
  }

  private static ReplenishmentSettingsResource toResource(StoreSettings settings) {
    return new ReplenishmentSettingsResource(
        settings.getCoverageDays(), settings.getSafetyDays(), settings.getPolicy());
  }
}
