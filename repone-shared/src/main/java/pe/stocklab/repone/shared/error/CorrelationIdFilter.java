package pe.stocklab.repone.shared.error;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.UUID;
import java.util.regex.Pattern;
import org.slf4j.MDC;
import org.springframework.web.filter.OncePerRequestFilter;

/** Reuses the X-Correlation-Id sent by the gateway, or creates one, and adds it to the logs. */
public class CorrelationIdFilter extends OncePerRequestFilter {

  private static final Pattern VALID_ID = Pattern.compile("^[A-Za-z0-9-]{1,64}$");

  @Override
  protected void doFilterInternal(
      HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
      throws ServletException, IOException {
    String received = request.getHeader(CorrelationIds.HEADER);
    String correlationId =
        received != null && VALID_ID.matcher(received).matches()
            ? received
            : UUID.randomUUID().toString();
    MDC.put(CorrelationIds.MDC_KEY, correlationId);
    response.setHeader(CorrelationIds.HEADER, correlationId);
    try {
      filterChain.doFilter(request, response);
    } finally {
      MDC.remove(CorrelationIds.MDC_KEY);
    }
  }
}
