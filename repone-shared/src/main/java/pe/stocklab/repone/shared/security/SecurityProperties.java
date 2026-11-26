package pe.stocklab.repone.shared.security;

import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Security settings shared by every servlet based microservice.
 *
 * @param jwt settings used to sign and verify access tokens
 * @param publicPaths Ant style paths that do not require an access token
 */
@ConfigurationProperties(prefix = "repone.security")
public record SecurityProperties(Jwt jwt, List<String> publicPaths) {

  public SecurityProperties {
    publicPaths = publicPaths == null ? List.of() : List.copyOf(publicPaths);
  }

  /**
   * @param secret HMAC key with at least 32 bytes
   * @param issuer value of the iss claim
   * @param expirationMinutes lifetime of an issued token
   */
  public record Jwt(String secret, String issuer, long expirationMinutes) {

    public Jwt {
      if (issuer == null || issuer.isBlank()) {
        issuer = "repone-identity";
      }
      if (expirationMinutes <= 0) {
        expirationMinutes = 480;
      }
    }
  }
}
