package pe.stocklab.repone.replenishment.domain.services;

import java.time.Clock;
import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalAdjusters;

/** Business days and weeks (Monday to Sunday) of the stores, in Lima time. */
public class BusinessCalendar {

  public static final ZoneId ZONE = ZoneId.of("America/Lima");

  private final Clock clock;

  public BusinessCalendar(Clock clock) {
    this.clock = clock;
  }

  public Instant now() {
    return clock.instant();
  }

  public LocalDate today() {
    return LocalDate.now(clock.withZone(ZONE));
  }

  public LocalDate businessDate(Instant instant) {
    return instant.atZone(ZONE).toLocalDate();
  }

  /** Monday of the current week: the weeks before it are complete. */
  public LocalDate currentWeekStart() {
    return today().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
  }

  /** Complete weeks between the first sale and the start of the current week. */
  public int completeWeeksSince(LocalDate firstSaleOn) {
    if (firstSaleOn == null) {
      return 0;
    }
    long days = ChronoUnit.DAYS.between(firstSaleOn, currentWeekStart());
    return days <= 0 ? 0 : (int) (days / 7);
  }
}
