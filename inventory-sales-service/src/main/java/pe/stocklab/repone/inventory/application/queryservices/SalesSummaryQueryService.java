package pe.stocklab.repone.inventory.application.queryservices;

import java.time.Clock;
import java.time.LocalDate;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.stocklab.repone.inventory.domain.model.views.DailySalesSummary;
import pe.stocklab.repone.inventory.domain.repositories.SaleRepository;

/** US06: how much the store sold on one day, to close the cash register. */
@Service
public class SalesSummaryQueryService {

  private final SaleRepository saleRepository;
  private final Clock clock;

  @Autowired
  public SalesSummaryQueryService(SaleRepository saleRepository) {
    this(saleRepository, Clock.system(StoreTime.ZONE));
  }

  SalesSummaryQueryService(SaleRepository saleRepository, Clock clock) {
    this.saleRepository = saleRepository;
    this.clock = clock;
  }

  public LocalDate today() {
    return LocalDate.now(clock);
  }

  @Transactional(readOnly = true)
  public DailySalesSummary summarize(UUID storeId, LocalDate date) {
    return saleRepository.summarize(
        storeId,
        date.atStartOfDay(StoreTime.ZONE).toInstant(),
        date.plusDays(1).atStartOfDay(StoreTime.ZONE).toInstant());
  }
}
