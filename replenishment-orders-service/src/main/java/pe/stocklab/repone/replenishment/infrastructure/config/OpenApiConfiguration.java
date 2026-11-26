package pe.stocklab.repone.replenishment.infrastructure.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
    info =
        @Info(
            title = "Repone Replenishment & Purchase Orders API",
            version = "v0.2.0",
            description =
                "Sugerencias de reposición, alertas de stock bajo y vencimiento, y órdenes de"
                    + " compra a proveedores de Repone.",
            contact = @Contact(name = "StockLab")),
    servers = {
      @Server(url = "http://localhost:8080", description = "API Gateway"),
      @Server(url = "http://localhost:8083", description = "Direct access to the service")
    },
    security = @SecurityRequirement(name = "bearerAuth"))
@SecurityScheme(
    name = "bearerAuth",
    type = SecuritySchemeType.HTTP,
    scheme = "bearer",
    bearerFormat = "JWT")
class OpenApiConfiguration {}
