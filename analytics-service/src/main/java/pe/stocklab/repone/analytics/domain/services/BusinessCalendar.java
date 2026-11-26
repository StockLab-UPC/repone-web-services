package pe.stocklab.repone.analytics.domain.services;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;

/** Sales are grouped by the business day of Lima, where every Repone store operates. */
public final class BusinessCalendar {

  public static final ZoneId ZONE = ZoneId.of("America/Lima");

  private BusinessCalendar() {}

  public static LocalDate businessDate(Instant instant) {
    return instant.atZone(ZONE).toLocalDate();
  }

  public static LocalDate today(Clock clock) {
    return LocalDate.now(clock.withZone(ZONE));
  }
}
