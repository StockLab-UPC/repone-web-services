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
 * Third link of the security chain (ADR01, ADR02): a request to /api/v1/suppliers/{supplierId}/...
 * only continues when the authenticated user works for that supplier. Otherwise it answers 404 and
 * logs the attempt, like {@link StoreMembershipFilter} does for stores.
 */
public class SupplierMembershipFilter extends OncePerRequestFilter {

  private static final Logger log = LoggerFactory.getLogger(SupplierMembershipFilter.class);
  private static final Pattern SUPPLIER_PATH =
      Pattern.compile("^/api/v1/suppliers/([^/]+)(/.*)?$");

  private final ErrorResponseWriter errorWriter;

  public SupplierMembershipFilter(ErrorResponseWriter errorWriter) {
    this.errorWriter = errorWriter;
  }

  @Override
  protected void doFilterInternal(
      HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
      throws ServletException, IOException {
    String path = request.getRequestURI().substring(request.getContextPath().length());
    Matcher matcher = SUPPLIER_PATH.matcher(path);
    if (!matcher.matches()) {
      filterChain.doFilter(request, response);
      return;
    }
    Object user = request.getAttribute(JwtAuthenticationFilter.AUTHENTICATED_USER_ATTRIBUTE);
    UUID supplierId = parseId(matcher.group(1));
    if (user instanceof AuthenticatedUser authenticated
        && supplierId != null
        && authenticated.canAccessSupplier(supplierId)) {
      filterChain.doFilter(request, response);
      return;
    }
    log.warn(
        "Denied access to supplier {} for user {} on {} {}",
        matcher.group(1),
        user instanceof AuthenticatedUser authenticated ? authenticated.userId() : "anonymous",
        request.getMethod(),
        path);
    errorWriter.write(
        response, HttpStatus.NOT_FOUND, "RESOURCE_NOT_FOUND", "No encontramos lo que busca");
  }

  private static UUID parseId(String value) {
    try {
      return UUID.fromString(value);
    } catch (IllegalArgumentException e) {
      return null;
    }
  }
}
