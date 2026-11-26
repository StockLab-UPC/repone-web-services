package pe.stocklab.repone.identity.application.commandservices;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pe.stocklab.repone.identity.domain.model.aggregates.User;
import pe.stocklab.repone.identity.domain.model.valueobjects.StoreAccess;
import pe.stocklab.repone.identity.domain.model.valueobjects.StoreRole;
import pe.stocklab.repone.identity.domain.model.valueobjects.SupplierAccess;
import pe.stocklab.repone.identity.domain.model.valueobjects.SupplierRole;
import pe.stocklab.repone.identity.domain.repositories.MembershipRepository;
import pe.stocklab.repone.identity.domain.repositories.SupplierMembershipRepository;
import pe.stocklab.repone.identity.domain.repositories.UserRepository;
import pe.stocklab.repone.identity.domain.services.PasswordHasher;
import pe.stocklab.repone.shared.error.UnauthorizedException;
import pe.stocklab.repone.shared.security.AuthenticatedUser;
import pe.stocklab.repone.shared.security.JwtTokenService;
import pe.stocklab.repone.shared.security.SecurityProperties;

class SignInCommandServiceTest {

  private static final UUID USER_ID = UUID.fromString("00000000-0000-4000-8000-000000000001");
  private static final UUID STORE_ID = UUID.fromString("00000000-0000-4000-8000-000000000101");
  private static final UUID SUPPLIER_ID = UUID.fromString("20000000-0000-4000-8000-000000000201");

  private final UserRepository userRepository = mock(UserRepository.class);
  private final MembershipRepository membershipRepository = mock(MembershipRepository.class);
  private final SupplierMembershipRepository supplierMembershipRepository =
      mock(SupplierMembershipRepository.class);
  private final PasswordHasher passwordHasher = mock(PasswordHasher.class);
  private final JwtTokenService tokenService =
      new JwtTokenService(
          new SecurityProperties.Jwt("test-secret-with-at-least-32-characters!", "repone-identity", 60));
  private SignInCommandService service;

  @BeforeEach
  void setUp() {
    service =
        new SignInCommandService(
            userRepository,
            membershipRepository,
            supplierMembershipRepository,
            passwordHasher,
            tokenService);
  }

  @Test
  void issuesATokenWithTheStoresOfTheUser() throws Exception {
    when(userRepository.findByEmail("rosa.quispe@repone.pe")).thenReturn(Optional.of(user(true)));
    when(passwordHasher.matches("Repone2026!", "hash")).thenReturn(true);
    when(membershipRepository.findActiveStoreAccessByUserId(USER_ID))
        .thenReturn(
            List.of(
                new StoreAccess(STORE_ID, "Bodega Rosa", "San Juan de Lurigancho", StoreRole.OWNER)));

    SessionResult result = service.handle(new SignInCommand(" Rosa.Quispe@repone.pe ", "Repone2026!"));

    AuthenticatedUser authenticated = tokenService.parse(result.token());
    assertThat(authenticated.userId()).isEqualTo(USER_ID);
    assertThat(authenticated.storeIds()).containsExactly(STORE_ID);
    assertThat(authenticated.supplierIds()).isEmpty();
    assertThat(result.stores()).extracting(StoreAccess::name).containsExactly("Bodega Rosa");
  }

  @Test
  void issuesATokenWithTheSuppliersOfADistributorExecutive() throws Exception {
    when(userRepository.findByEmail("rosa.quispe@repone.pe")).thenReturn(Optional.of(user(true)));
    when(passwordHasher.matches("Repone2026!", "hash")).thenReturn(true);
    when(supplierMembershipRepository.findActiveSupplierAccessByUserId(USER_ID))
        .thenReturn(
            List.of(
                new SupplierAccess(
                    SUPPLIER_ID, "Distribuidora Lima Norte", SupplierRole.EXECUTIVE)));

    SessionResult result = service.handle(new SignInCommand("rosa.quispe@repone.pe", "Repone2026!"));

    assertThat(tokenService.parse(result.token()).supplierIds()).containsExactly(SUPPLIER_ID);
    assertThat(result.suppliers()).hasSize(1);
  }

  @Test
  void rejectsAWrongPassword() throws Exception {
    when(userRepository.findByEmail("rosa.quispe@repone.pe")).thenReturn(Optional.of(user(true)));
    when(passwordHasher.matches(anyString(), anyString())).thenReturn(false);

    assertThatThrownBy(() -> service.handle(new SignInCommand("rosa.quispe@repone.pe", "wrong")))
        .isInstanceOf(UnauthorizedException.class);
    verify(membershipRepository, never()).findActiveStoreAccessByUserId(USER_ID);
  }

  @Test
  void rejectsAnInactiveUser() throws Exception {
    when(userRepository.findByEmail("rosa.quispe@repone.pe")).thenReturn(Optional.of(user(false)));
    when(passwordHasher.matches(anyString(), anyString())).thenReturn(true);

    assertThatThrownBy(() -> service.handle(new SignInCommand("rosa.quispe@repone.pe", "Repone2026!")))
        .isInstanceOf(UnauthorizedException.class);
  }

  @Test
  void rejectsAnUnknownEmail() {
    when(userRepository.findByEmail(anyString())).thenReturn(Optional.empty());

    assertThatThrownBy(() -> service.handle(new SignInCommand("nadie@repone.pe", "Repone2026!")))
        .isInstanceOf(UnauthorizedException.class);
  }

  private static User user(boolean active) throws Exception {
    var constructor = User.class.getDeclaredConstructor();
    constructor.setAccessible(true);
    User user = constructor.newInstance();
    set(user, "id", USER_ID);
    set(user, "email", "rosa.quispe@repone.pe");
    set(user, "passwordHash", "hash");
    set(user, "fullName", "Rosa Quispe");
    set(user, "active", active);
    return user;
  }

  private static void set(User user, String field, Object value) throws Exception {
    Field declared = User.class.getDeclaredField(field);
    declared.setAccessible(true);
    declared.set(user, value);
  }
}
