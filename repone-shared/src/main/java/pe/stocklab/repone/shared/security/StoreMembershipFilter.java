package pe.stocklab.repone.shared.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.web.filter.OncePerRequestFilter;
import pe.stocklab.repone.shared.error.ErrorResponseWriter;

/**
 * Second link of the security chain (ADR01, ADR02): a request to /api/v1/stores/{storeId}/... only
 * continues when the authenticated user has a membership in that store. Otherwise it answers 404,
 * so the caller cannot learn whether the store exists, and the attempt is logged.
 */
public class StoreMembershipFilter extends OncePerRequestFilter {

  private static final Logger log = LoggerFactory.getLogger(StoreMembershipFilter.class);
  private static final Pattern STORE_PATH = Pattern.compile("^/api/v1/stores/([^/]+)(/.*)?$");

  private final ErrorResponseWriter errorWriter;

  public StoreMembershipFilter(ErrorResponseWriter errorWriter) {
    this.errorWriter = errorWriter;
  }

  @Override
  protected void doFilterInternal(
      HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
      throws ServletException, IOException {
    String path = request.getRequestURI().substring(request.getContextPath().length());
    Matcher matcher = STORE_PATH.matcher(path);
    if (!matcher.matches()) {
      filterChain.doFilter(request, response);
      return;
    }
    Object user = request.getAttribute(JwtAuthenticationFilter.AUTHENTICATED_USER_ATTRIBUTE);
    UUID storeId = parseStoreId(matcher.group(1));
    if (user instanceof AuthenticatedUser authenticated
        && storeId != null
        && authenticated.canAccessStore(storeId)) {
      filterChain.doFilter(request, response);
      return;
    }
    log.warn(
        "Denied access to store {} for user {} on {} {}",
        matcher.group(1),
        user instanceof AuthenticatedUser authenticated ? authenticated.userId() : "anonymous",
        request.getMethod(),
        path);
    errorWriter.write(
        response, HttpStatus.NOT_FOUND, "RESOURCE_NOT_FOUND", "No encontramos lo que busca");
  }

  private static UUID parseStoreId(String value) {
    try {
      return UUID.fromString(value);
    } catch (IllegalArgumentException e) {
      return null;
    }
  }
}
