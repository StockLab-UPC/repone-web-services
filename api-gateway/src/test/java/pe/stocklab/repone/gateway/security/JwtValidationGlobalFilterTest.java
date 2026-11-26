package pe.stocklab.repone.gateway.security;

import static org.assertj.core.api.Assertions.assertThat;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.jupiter.api.Test;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import reactor.core.publisher.Mono;

class JwtValidationGlobalFilterTest {

  private static final String SECRET = "gateway-test-secret-with-32-characters!";

  private final JwtValidationGlobalFilter filter =
      new JwtValidationGlobalFilter(
          new GatewaySecurityProperties(
              new GatewaySecurityProperties.Jwt(SECRET, "repone-identity"),
              List.of("/api/v1/auth/**")));

  @Test
  void letsThePublicSignInPathThrough() {
    AtomicBoolean routed = new AtomicBoolean();
    var exchange = MockServerWebExchange.from(MockServerHttpRequest.post("/api/v1/auth/sessions"));

    filter.filter(exchange, chain(routed)).block();

    assertThat(routed).isTrue();
    assertThat(exchange.getResponse().getHeaders().getFirst("X-Correlation-Id")).isNotBlank();
  }

  @Test
  void rejectsARequestWithoutToken() {
    AtomicBoolean routed = new AtomicBoolean();
    var exchange = MockServerWebExchange.from(MockServerHttpRequest.get("/api/v1/me/stores"));

    filter.filter(exchange, chain(routed)).block();

    assertThat(routed).isFalse();
    assertThat(exchange.getResponse().getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
  }

  @Test
  void routesARequestWithAValidToken() {
    AtomicBoolean routed = new AtomicBoolean();
    String token =
        Jwts.builder()
            .issuer("repone-identity")
            .subject("00000000-0000-4000-8000-000000000001")
            .expiration(Date.from(Instant.now().plusSeconds(60)))
            .signWith(Keys.hmacShaKeyFor(SECRET.getBytes(StandardCharsets.UTF_8)))
            .compact();
    var exchange =
        MockServerWebExchange.from(
            MockServerHttpRequest.get("/api/v1/me/stores")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token));

    filter.filter(exchange, chain(routed)).block();

    assertThat(routed).isTrue();
  }

  @Test
  void rejectsATokenSignedWithAnotherKey() {
    AtomicBoolean routed = new AtomicBoolean();
    String token =
        Jwts.builder()
            .issuer("repone-identity")
            .subject("someone")
            .signWith(
                Keys.hmacShaKeyFor("another-secret-with-at-least-32-chars!!".getBytes(StandardCharsets.UTF_8)))
            .compact();
    var exchange =
        MockServerWebExchange.from(
            MockServerHttpRequest.get("/api/v1/stores/x/products")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token));

    filter.filter(exchange, chain(routed)).block();

    assertThat(routed).isFalse();
    assertThat(exchange.getResponse().getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
  }

  private static GatewayFilterChain chain(AtomicBoolean routed) {
    return exchange -> {
      routed.set(true);
      return Mono.empty();
    };
  }
}
