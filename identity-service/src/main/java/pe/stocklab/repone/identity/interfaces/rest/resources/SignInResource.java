package pe.stocklab.repone.identity.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SignInResource(
    @Schema(example = "rosa.quispe@repone.pe") @NotBlank @Email @Size(max = 254) String email,
    @Schema(example = "Repone2026!") @NotBlank @Size(max = 100) String password) {}
