package pe.stocklab.repone.gateway.security;

import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.util.UUID;
import java.util.regex.Pattern;
import javax.crypto.SecretKey;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

/**
 * Verifies signature, issuer and expiration of the bearer token before routing (Iteration 1).
 * Each microservice checks it again together with the store membership (ADR01).
 */
@Component
public class JwtValidationGlobalFilter implements GlobalFilter, Ordered {

  static final String CORRELATION_HEADER = "X-Correlation-Id";
  private static final String BEARER_PREFIX = "Bearer ";
  private static final Pattern VALID_CORRELATION_ID = Pattern.compile("^[A-Za-z0-9-]{1,64}$");

  private final SecretKey key;
  private final GatewaySecurityProperties properties;
  private final AntPathMatcher pathMatcher = new AntPathMatcher();

  public JwtValidationGlobalFilter(GatewaySecurityProperties properties) {
    String secret = properties.jwt() == null ? null : properties.jwt().secret();
    if (secret == null || secret.getBytes(StandardCharsets.UTF_8).length < 32) {
      throw new IllegalStateException("repone.security.jwt.secret must have at least 32 bytes");
    }
    this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    this.properties = properties;
  }

  @Override
  public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
    String received = exchange.getRequest().getHeaders().getFirst(CORRELATION_HEADER);
    String correlationId =
        received != null && VALID_CORRELATION_ID.matcher(received).matches()
            ? received
            : UUID.randomUUID().toString();
    ServerHttpRequest request =
        exchange.getRequest().mutate().header(CORRELATION_HEADER, correlationId).build();
    ServerWebExchange mutated = exchange.mutate().request(request).build();
    mutated.getResponse().getHeaders().set(CORRELATION_HEADER, correlationId);

    String path = request.getPath().pathWithinApplication().value();
    if (HttpMethod.OPTIONS.equals(request.getMethod()) || isPublic(path)) {
      return chain.filter(mutated);
    }
    String header = request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
    if (header == null || !header.startsWith(BEARER_PREFIX)) {
      return reject(mutated.getResponse(), correlationId, "Debe iniciar sesión para continuar");
    }
    try {
      Jwts.parser()
          .verifyWith(key)
          .requireIssuer(properties.jwt().issuer())
          .build()
          .parseSignedClaims(header.substring(BEARER_PREFIX.length()).trim());
    } catch (JwtException | IllegalArgumentException e) {
      return reject(
          mutated.getResponse(),
          correlationId,
          "Su sesión no es válida o venció. Inicie sesión otra vez");
    }
    return chain.filter(mutated);
  }

  @Override
  public int getOrder() {
    return Ordered.HIGHEST_PRECEDENCE + 100;
  }

  private boolean isPublic(String path) {
    return properties.publicPaths().stream().anyMatch(pattern -> pathMatcher.match(pattern, path));
  }

  private static Mono<Void> reject(ServerHttpResponse response, String correlationId, String message) {
    response.setStatusCode(HttpStatus.UNAUTHORIZED);
    response.getHeaders().setContentType(MediaType.APPLICATION_JSON);
    String body =
        "{\"code\":\"UNAUTHORIZED\",\"message\":\"%s\",\"correlationId\":\"%s\"}"
            .formatted(message, correlationId);
    DataBuffer buffer = response.bufferFactory().wrap(body.getBytes(StandardCharsets.UTF_8));
    return response.writeWith(Mono.just(buffer));
  }
}
