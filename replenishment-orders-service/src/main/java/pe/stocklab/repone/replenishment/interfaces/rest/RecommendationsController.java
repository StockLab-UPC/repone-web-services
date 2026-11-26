package pe.stocklab.repone.replenishment.interfaces.rest;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import pe.stocklab.repone.replenishment.application.commandservices.RecommendationCommandService;
import pe.stocklab.repone.replenishment.application.queryservices.RecommendationQueryService;
import pe.stocklab.repone.replenishment.interfaces.rest.resources.AdjustSuggestionResource;
import pe.stocklab.repone.replenishment.interfaces.rest.resources.RecommendationResource;
import pe.stocklab.repone.replenishment.interfaces.rest.transform.RecommendationResourceAssembler;
import pe.stocklab.repone.shared.error.ErrorResponse;
import pe.stocklab.repone.shared.security.CurrentUser;

@RestController
@RequestMapping(
    value = "/api/v1/stores/{storeId}/recommendations",
    produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Recommendations", description = "Sugerencias de reposición del local")
public class RecommendationsController {

  private final RecommendationQueryService queryService;
  private final RecommendationCommandService commandService;

  public RecommendationsController(
      RecommendationQueryService queryService, RecommendationCommandService commandService) {
    this.queryService = queryService;
    this.commandService = commandService;
  }

  @GetMapping
  @Operation(
      summary = "List replenishment suggestions",
      description =
          "US07 y US08. Calcula para cada producto la rotación de las cuatro semanas completas "
              + "anteriores y la cantidad sugerida, con una frase que explica de dónde sale. Con "
              + "menos de cuatro semanas de ventas el producto aparece como LEARNING.")
  @ApiResponse(responseCode = "200", description = "Sugerencias, las más grandes primero")
  @ApiResponse(
      responseCode = "404",
      description = "El local no existe o el usuario no pertenece a él",
      content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
  public List<RecommendationResource> listRecommendations(
      @PathVariable UUID storeId,
      @Parameter(description = "true lista todos los productos del local")
          @RequestParam(defaultValue = "false")
          boolean all) {
    return queryService.list(storeId, all).stream()
        .map(RecommendationResourceAssembler::toResource)
        .toList();
  }

  @PutMapping(value = "/{productId}/adjustment", consumes = MediaType.APPLICATION_JSON_VALUE)
  @Operation(
      summary = "Adjust a suggested quantity",
      description =
          "US09. Guarda la cantidad que aprueba el dueño junto con la sugerida original. El "
              + "ajuste se usa al generar el pedido.")
  @ApiResponse(responseCode = "200", description = "Sugerencia con la cantidad aprobada")
  @ApiResponse(
      responseCode = "404",
      description = "El producto no existe en el local",
      content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
  public RecommendationResource adjust(
      @PathVariable UUID storeId,
      @PathVariable UUID productId,
      @Valid @RequestBody AdjustSuggestionResource resource) {
    return RecommendationResourceAssembler.toResource(
        commandService.adjust(
            storeId, productId, resource.approvedQuantity(), CurrentUser.get().userId()));
  }

  @DeleteMapping("/{productId}/adjustment")
  @Operation(
      summary = "Go back to the suggested quantity",
      description = "US09. Descarta el ajuste del dueño; vuelve a valer la cantidad sugerida.")
  @ApiResponse(responseCode = "204", description = "Ajuste descartado")
  @ApiResponse(
      responseCode = "404",
      description = "El producto no existe en el local",
      content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
  public ResponseEntity<Void> revert(@PathVariable UUID storeId, @PathVariable UUID productId) {
    commandService.revert(storeId, productId);
    return ResponseEntity.noContent().build();
  }
}
