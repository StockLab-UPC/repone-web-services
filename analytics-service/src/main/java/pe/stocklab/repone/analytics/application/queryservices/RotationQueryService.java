package pe.stocklab.repone.analytics.application.queryservices;

import java.time.Clock;
import java.time.LocalDate;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.stocklab.repone.analytics.domain.model.valueobjects.RotationReport;
import pe.stocklab.repone.analytics.domain.repositories.RotationRepository;
import pe.stocklab.repone.analytics.domain.services.BusinessCalendar;
import pe.stocklab.repone.analytics.domain.services.RotationReportCalculator;

/** US17: rotation of the supplier's products by zone over the last weeks, ending today. */
@Service
public class RotationQueryService {

  static final int MAX_WEEKS = 12;

  private final RotationRepository rotationRepository;
  private final Clock clock;

  public RotationQueryService(RotationRepository rotationRepository, Clock clock) {
    this.rotationRepository = rotationRepository;
    this.clock = clock;
  }

  @Transactional(readOnly = true)
  public RotationReport rotation(UUID supplierId, int requestedWeeks) {
    int weeks = Math.clamp(requestedWeeks, 1, MAX_WEEKS);
    LocalDate to = BusinessCalendar.today(clock);
    LocalDate from = to.minusDays(weeks * 7L - 1);
    return RotationReportCalculator.calculate(
        supplierId,
        from,
        to,
        weeks,
        rotationRepository.findSupplierSnapshots(supplierId, from, to));
  }
}
