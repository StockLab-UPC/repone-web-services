package pe.stocklab.repone.shared.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Collection;
import java.util.Date;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import javax.crypto.SecretKey;

/** Issues and verifies the HS256 access tokens used between the clients and the microservices. */
public class JwtTokenService {

  private static final int MIN_SECRET_BYTES = 32;
  private static final String EMAIL_CLAIM = "email";
  private static final String STORES_CLAIM = "stores";
  private static final String SUPPLIERS_CLAIM = "suppliers";

  private final SecretKey key;
  private final SecurityProperties.Jwt properties;
  private final Clock clock;

  public JwtTokenService(SecurityProperties.Jwt properties) {
    this(properties, Clock.systemUTC());
  }

  public JwtTokenService(SecurityProperties.Jwt properties, Clock clock) {
    if (properties == null
        || properties.secret() == null
        || properties.secret().getBytes(StandardCharsets.UTF_8).length < MIN_SECRET_BYTES) {
      throw new IllegalStateException(
          "repone.security.jwt.secret must have at least " + MIN_SECRET_BYTES + " bytes");
    }
    this.key = Keys.hmacShaKeyFor(properties.secret().getBytes(StandardCharsets.UTF_8));
    this.properties = properties;
    this.clock = clock;
  }

  public IssuedToken issue(UUID userId, String email, Collection<UUID> storeIds) {
    return issue(userId, email, storeIds, List.of());
  }

  public IssuedToken issue(
      UUID userId, String email, Collection<UUID> storeIds, Collection<UUID> supplierIds) {
    Instant issuedAt = clock.instant();
    Instant expiresAt = issuedAt.plus(Duration.ofMinutes(properties.expirationMinutes()));
    String token =
        Jwts.builder()
            .issuer(properties.issuer())
            .subject(userId.toString())
            .claim(EMAIL_CLAIM, email)
            .claim(STORES_CLAIM, storeIds.stream().map(UUID::toString).toList())
            .claim(SUPPLIERS_CLAIM, supplierIds.stream().map(UUID::toString).toList())
            .issuedAt(Date.from(issuedAt))
            .expiration(Date.from(expiresAt))
            .signWith(key)
            .compact();
    return new IssuedToken(token, expiresAt);
  }

  public AuthenticatedUser parse(String token) {
    try {
      Claims claims =
          Jwts.parser()
              .verifyWith(key)
              .requireIssuer(properties.issuer())
              .clock(() -> Date.from(clock.instant()))
              .build()
              .parseSignedClaims(token)
              .getPayload();
      return new AuthenticatedUser(
          UUID.fromString(claims.getSubject()),
          claims.get(EMAIL_CLAIM, String.class),
          uuidClaim(claims, STORES_CLAIM),
          uuidClaim(claims, SUPPLIERS_CLAIM));
    } catch (JwtException | IllegalArgumentException e) {
      throw new InvalidTokenException("The access token is invalid or expired", e);
    }
  }

  private static Set<UUID> uuidClaim(Claims claims, String name) {
    List<?> values = claims.get(name, List.class);
    return values == null
        ? Set.of()
        : values.stream()
            .map(Object::toString)
            .map(UUID::fromString)
            .collect(Collectors.toUnmodifiableSet());
  }
}
