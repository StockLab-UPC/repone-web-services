package pe.stocklab.repone.analytics.interfaces.rest;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.UUID;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import pe.stocklab.repone.analytics.application.queryservices.RotationQueryService;
import pe.stocklab.repone.analytics.interfaces.rest.resources.RotationResource;
import pe.stocklab.repone.analytics.interfaces.rest.transform.RotationResourceAssembler;
import pe.stocklab.repone.shared.error.ErrorResponse;

@RestController
@RequestMapping(
    value = "/api/v1/suppliers/{supplierId}/rotation",
    produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Rotation", description = "Panel de rotación por zona de la distribuidora")
public class RotationController {

  private final RotationQueryService rotationQueryService;

  public RotationController(RotationQueryService rotationQueryService) {
    this.rotationQueryService = rotationQueryService;
  }

  @GetMapping
  @Operation(
      summary = "Get the rotation by zone",
      description =
          "US17. Unidades vendidas de los productos de la distribuidora en los locales que la "
              + "autorizaron, agrupadas por zona y por producto, y los locales que están por "
              + "quedarse sin stock primero (menos días de cobertura).")
  @ApiResponse(responseCode = "200", description = "Panel de rotación")
  @ApiResponse(
      responseCode = "404",
      description = "La distribuidora no existe o el usuario no trabaja en ella",
      content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
  public RotationResource getRotation(
      @PathVariable UUID supplierId,
      @Parameter(description = "Semanas hacia atrás, entre 1 y 12")
          @RequestParam(defaultValue = "4")
          int weeks) {
    return RotationResourceAssembler.toResource(
        rotationQueryService.rotation(supplierId, weeks));
  }
}
