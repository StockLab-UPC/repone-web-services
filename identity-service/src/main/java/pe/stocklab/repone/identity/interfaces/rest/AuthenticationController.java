package pe.stocklab.repone.identity.interfaces.rest;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pe.stocklab.repone.identity.application.commandservices.SignInCommand;
import pe.stocklab.repone.identity.application.commandservices.SignInCommandService;
import pe.stocklab.repone.identity.interfaces.rest.resources.SessionResource;
import pe.stocklab.repone.identity.interfaces.rest.resources.SignInResource;
import pe.stocklab.repone.identity.interfaces.rest.transform.SessionResourceAssembler;
import pe.stocklab.repone.shared.error.ErrorResponse;

@RestController
@RequestMapping(value = "/api/v1/auth/sessions", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Authentication", description = "Inicio de sesión de los usuarios de Repone")
public class AuthenticationController {

  private final SignInCommandService signInCommandService;

  public AuthenticationController(SignInCommandService signInCommandService) {
    this.signInCommandService = signInCommandService;
  }

  @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
  @SecurityRequirements
  @Operation(
      summary = "Sign in",
      description =
          "Valida el correo y la contraseña y devuelve un token JWT con los locales y las"
              + " distribuidoras del usuario.")
  @ApiResponse(responseCode = "201", description = "Sesión creada")
  @ApiResponse(
      responseCode = "401",
      description = "Credenciales no válidas",
      content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
  public ResponseEntity<SessionResource> signIn(@Valid @RequestBody SignInResource resource) {
    var result = signInCommandService.handle(new SignInCommand(resource.email(), resource.password()));
    return ResponseEntity.status(HttpStatus.CREATED)
        .body(SessionResourceAssembler.toResource(result));
  }
}
