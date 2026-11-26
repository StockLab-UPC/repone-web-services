package pe.stocklab.repone.gateway.security;

import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "repone.security")
public record GatewaySecurityProperties(Jwt jwt, List<String> publicPaths) {

  public GatewaySecurityProperties {
    publicPaths = publicPaths == null ? List.of() : List.copyOf(publicPaths);
  }

  public record Jwt(String secret, String issuer) {}
}
