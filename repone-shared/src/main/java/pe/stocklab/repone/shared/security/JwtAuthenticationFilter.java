package pe.stocklab.repone.shared.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.filter.OncePerRequestFilter;
import pe.stocklab.repone.shared.error.ErrorResponseWriter;

/**
 * First link of the security chain: verifies the bearer token and stores the authenticated user
 * as a request attribute. Requests without a valid token end here with 401.
 */
public class JwtAuthenticationFilter extends OncePerRequestFilter {

  public static final String AUTHENTICATED_USER_ATTRIBUTE = AuthenticatedUser.class.getName();
  private static final String BEARER_PREFIX = "Bearer ";

  private final JwtTokenService tokenService;
  private final ErrorResponseWriter errorWriter;
  private final List<String> publicPaths;
  private final AntPathMatcher pathMatcher = new AntPathMatcher();

  public JwtAuthenticationFilter(
      JwtTokenService tokenService, ErrorResponseWriter errorWriter, List<String> publicPaths) {
    this.tokenService = tokenService;
    this.errorWriter = errorWriter;
    this.publicPaths = List.copyOf(publicPaths);
  }

  @Override
  protected boolean shouldNotFilter(HttpServletRequest request) {
    String path = request.getRequestURI().substring(request.getContextPath().length());
    return HttpMethod.OPTIONS.matches(request.getMethod())
        || publicPaths.stream().anyMatch(pattern -> pathMatcher.match(pattern, path));
  }

  @Override
  protected void doFilterInternal(
      HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
      throws ServletException, IOException {
    String header = request.getHeader(HttpHeaders.AUTHORIZATION);
    if (header == null || !header.startsWith(BEARER_PREFIX)) {
      errorWriter.write(
          response, HttpStatus.UNAUTHORIZED, "UNAUTHORIZED", "Debe iniciar sesión para continuar");
      return;
    }
    try {
      AuthenticatedUser user = tokenService.parse(header.substring(BEARER_PREFIX.length()).trim());
      request.setAttribute(AUTHENTICATED_USER_ATTRIBUTE, user);
    } catch (InvalidTokenException e) {
      errorWriter.write(
          response,
          HttpStatus.UNAUTHORIZED,
          "INVALID_TOKEN",
          "Su sesión no es válida o venció. Inicie sesión otra vez");
      return;
    }
    filterChain.doFilter(request, response);
  }
}
