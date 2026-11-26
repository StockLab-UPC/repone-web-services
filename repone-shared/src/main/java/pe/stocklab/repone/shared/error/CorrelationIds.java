package pe.stocklab.repone.shared.error;

import org.slf4j.MDC;

/** Access to the correlation id of the current request. */
public final class CorrelationIds {

  public static final String HEADER = "X-Correlation-Id";
  public static final String MDC_KEY = "correlationId";

  private CorrelationIds() {}

  public static String current() {
    String value = MDC.get(MDC_KEY);
    return value == null ? "n/a" : value;
  }
}
