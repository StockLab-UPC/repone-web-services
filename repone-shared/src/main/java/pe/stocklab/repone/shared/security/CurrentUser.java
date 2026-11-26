package pe.stocklab.repone.shared.security;

import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import pe.stocklab.repone.shared.error.UnauthorizedException;

/** Gives the controllers access to the user resolved by {@link JwtAuthenticationFilter}. */
public final class CurrentUser {

  private CurrentUser() {}

  public static AuthenticatedUser get() {
    Object user =
        RequestContextHolder.currentRequestAttributes()
            .getAttribute(
                JwtAuthenticationFilter.AUTHENTICATED_USER_ATTRIBUTE,
                RequestAttributes.SCOPE_REQUEST);
    if (user instanceof AuthenticatedUser authenticated) {
      return authenticated;
    }
    throw new UnauthorizedException("UNAUTHORIZED", "Debe iniciar sesión para continuar");
  }
}
