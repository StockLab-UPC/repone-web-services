package pe.stocklab.repone.inventory.application.queryservices;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.stocklab.repone.inventory.domain.model.views.LotView;
import pe.stocklab.repone.inventory.domain.repositories.LotRepository;

/** US11: lots with units left that expire within the next days (30 by default). */
@Service
public class LotQueryService {

  static final int MAX_DAYS = 365;

  private final LotRepository lotRepository;
  private final Clock clock;

  @Autowired
  public LotQueryService(LotRepository lotRepository) {
    this(lotRepository, Clock.system(StoreTime.ZONE));
  }

  LotQueryService(LotRepository lotRepository, Clock clock) {
    this.lotRepository = lotRepository;
    this.clock = clock;
  }

  @Transactional(readOnly = true)
  public List<LotView> findExpiring(UUID storeId, int withinDays) {
    LocalDate until = today().plusDays(Math.clamp(withinDays, 0, MAX_DAYS));
    return lotRepository.findExpiring(storeId, until);
  }

  public LocalDate today() {
    return LocalDate.now(clock);
  }
}
