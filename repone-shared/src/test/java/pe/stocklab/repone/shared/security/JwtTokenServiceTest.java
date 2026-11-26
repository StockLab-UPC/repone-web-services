package pe.stocklab.repone.shared.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class JwtTokenServiceTest {

  private static final SecurityProperties.Jwt PROPERTIES =
      new SecurityProperties.Jwt("test-secret-with-at-least-32-characters!", "repone-identity", 60);
  private static final UUID USER_ID = UUID.fromString("00000000-0000-4000-8000-000000000001");
  private static final UUID STORE_ID = UUID.fromString("00000000-0000-4000-8000-000000000101");

  private final JwtTokenService service = new JwtTokenService(PROPERTIES);

  @Test
  void parsesTheUserAndStoresOfAnIssuedToken() {
    IssuedToken token = service.issue(USER_ID, "rosa.quispe@repone.pe", List.of(STORE_ID));

    AuthenticatedUser user = service.parse(token.value());

    assertThat(user.userId()).isEqualTo(USER_ID);
    assertThat(user.email()).isEqualTo("rosa.quispe@repone.pe");
    assertThat(user.canAccessStore(STORE_ID)).isTrue();
    assertThat(user.canAccessStore(UUID.randomUUID())).isFalse();
  }

  @Test
  void carriesTheSuppliersOfADistributorExecutive() {
    UUID supplierId = UUID.fromString("20000000-0000-4000-8000-000000000201");
    IssuedToken token =
        service.issue(USER_ID, "carla@distribuidora.pe", List.of(), List.of(supplierId));

    AuthenticatedUser user = service.parse(token.value());

    assertThat(user.canAccessSupplier(supplierId)).isTrue();
    assertThat(user.canAccessSupplier(UUID.randomUUID())).isFalse();
    assertThat(user.storeIds()).isEmpty();
  }

  @Test
  void rejectsATamperedToken() {
    String token = service.issue(USER_ID, "rosa.quispe@repone.pe", List.of(STORE_ID)).value();
    String tampered = token.substring(0, token.length() - 2) + "xx";

    assertThatThrownBy(() -> service.parse(tampered)).isInstanceOf(InvalidTokenException.class);
  }

  @Test
  void rejectsAnExpiredToken() {
    Clock past = Clock.fixed(Instant.now().minus(Duration.ofHours(2)), ZoneOffset.UTC);
    String token =
        new JwtTokenService(PROPERTIES, past).issue(USER_ID, "rosa@repone.pe", List.of()).value();

    assertThatThrownBy(() -> service.parse(token)).isInstanceOf(InvalidTokenException.class);
  }

  @Test
  void refusesAShortSecret() {
    assertThatThrownBy(
            () -> new JwtTokenService(new SecurityProperties.Jwt("short", "repone-identity", 60)))
        .isInstanceOf(IllegalStateException.class);
  }
}
