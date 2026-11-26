package pe.stocklab.repone.identity.application.commandservices;

import java.util.List;
import java.util.Locale;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.stocklab.repone.identity.domain.model.aggregates.User;
import pe.stocklab.repone.identity.domain.model.valueobjects.StoreAccess;
import pe.stocklab.repone.identity.domain.model.valueobjects.SupplierAccess;
import pe.stocklab.repone.identity.domain.repositories.MembershipRepository;
import pe.stocklab.repone.identity.domain.repositories.SupplierMembershipRepository;
import pe.stocklab.repone.identity.domain.repositories.UserRepository;
import pe.stocklab.repone.identity.domain.services.PasswordHasher;
import pe.stocklab.repone.shared.error.UnauthorizedException;
import pe.stocklab.repone.shared.security.IssuedToken;
import pe.stocklab.repone.shared.security.JwtTokenService;

/**
 * Validates the credentials and issues a token with the stores and the suppliers of the user
 * (TS02, T03).
 */
@Service
public class SignInCommandService {

  private static final String INVALID_CREDENTIALS = "El correo o la contraseña no son correctos";

  private final UserRepository userRepository;
  private final MembershipRepository membershipRepository;
  private final SupplierMembershipRepository supplierMembershipRepository;
  private final PasswordHasher passwordHasher;
  private final JwtTokenService tokenService;

  public SignInCommandService(
      UserRepository userRepository,
      MembershipRepository membershipRepository,
      SupplierMembershipRepository supplierMembershipRepository,
      PasswordHasher passwordHasher,
      JwtTokenService tokenService) {
    this.userRepository = userRepository;
    this.membershipRepository = membershipRepository;
    this.supplierMembershipRepository = supplierMembershipRepository;
    this.passwordHasher = passwordHasher;
    this.tokenService = tokenService;
  }

  @Transactional(readOnly = true)
  public SessionResult handle(SignInCommand command) {
    String email = command.email().trim().toLowerCase(Locale.ROOT);
    User user =
        userRepository
            .findByEmail(email)
            .filter(User::isActive)
            .filter(found -> passwordHasher.matches(command.password(), found.getPasswordHash()))
            .orElseThrow(() -> new UnauthorizedException("INVALID_CREDENTIALS", INVALID_CREDENTIALS));
    List<StoreAccess> stores = membershipRepository.findActiveStoreAccessByUserId(user.getId());
    List<SupplierAccess> suppliers =
        supplierMembershipRepository.findActiveSupplierAccessByUserId(user.getId());
    IssuedToken token =
        tokenService.issue(
            user.getId(),
            user.getEmail(),
            stores.stream().map(StoreAccess::storeId).toList(),
            suppliers.stream().map(SupplierAccess::supplierId).toList());
    return new SessionResult(token.value(), token.expiresAt(), user, stores, suppliers);
  }
}
