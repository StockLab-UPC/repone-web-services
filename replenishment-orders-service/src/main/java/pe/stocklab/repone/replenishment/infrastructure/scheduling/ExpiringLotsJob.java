package pe.stocklab.repone.replenishment.infrastructure.scheduling;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import pe.stocklab.repone.replenishment.application.commandservices.AlertCommandService;

/** US11: every morning, lots that entered the 30 day window raise their alert. */
@Component
class ExpiringLotsJob {

  private static final Logger log = LoggerFactory.getLogger(ExpiringLotsJob.class);

  private final AlertCommandService alertCommandService;

  ExpiringLotsJob(AlertCommandService alertCommandService) {
    this.alertCommandService = alertCommandService;
  }

  @Scheduled(cron = "${repone.alerts.expiration-check-cron}", zone = "America/Lima")
  void checkExpiringLots() {
    int lots = alertCommandService.checkExpiringLots();
    log.info("Checked {} lots about to expire", lots);
  }
}
