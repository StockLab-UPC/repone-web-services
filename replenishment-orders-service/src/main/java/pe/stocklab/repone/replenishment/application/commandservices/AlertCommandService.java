package pe.stocklab.repone.replenishment.application.commandservices;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.stocklab.repone.replenishment.domain.model.aggregates.Alert;
import pe.stocklab.repone.replenishment.domain.model.projections.ProductMetrics;
import pe.stocklab.repone.replenishment.domain.model.projections.TrackedLot;
import pe.stocklab.repone.replenishment.domain.model.valueobjects.AlertType;
import pe.stocklab.repone.replenishment.domain.repositories.AlertRepository;
import pe.stocklab.repone.replenishment.domain.repositories.ProductMetricsRepository;
import pe.stocklab.repone.replenishment.domain.repositories.TrackedLotRepository;
import pe.stocklab.repone.replenishment.domain.services.BusinessCalendar;
import pe.stocklab.repone.shared.error.ResourceNotFoundException;

/**
 * US10 and US11: stores one alert per low stock episode and one per lot that expires within 30
 * days; alerts are available in the web portal.
 */
@Service
public class AlertCommandService {

  public static final int EXPIRATION_WINDOW_DAYS = 30;

  private final AlertRepository alertRepository;
  private final ProductMetricsRepository productRepository;
  private final TrackedLotRepository lotRepository;
  private final BusinessCalendar calendar;

  public AlertCommandService(
      AlertRepository alertRepository,
      ProductMetricsRepository productRepository,
      TrackedLotRepository lotRepository,
      BusinessCalendar calendar) {
    this.alertRepository = alertRepository;
    this.productRepository = productRepository;
    this.lotRepository = lotRepository;
    this.calendar = calendar;
  }

  /** Called when the product has just reached its reorder point. */
  @Transactional
  public void raiseLowStock(ProductMetrics product) {
    String episode = "low-stock-" + product.getLowStockEpisodes();
    raise(
        product.getStoreId(),
        product.getProductId(),
        AlertType.LOW_STOCK,
        episode,
        lowStockMessage(product));
  }

  /** Raises the expiration alert of the lot once, when it has units and expires soon. */
  @Transactional
  public void raiseExpiringIfDue(TrackedLot lot) {
    LocalDate today = calendar.today();
    if (!lot.expiresWithin(today, EXPIRATION_WINDOW_DAYS)) {
      return;
    }
    String name =
        productRepository
            .findById(lot.getProductId())
            .map(ProductMetrics::displayName)
            .orElse("un producto");
    raise(
        lot.getStoreId(),
        lot.getProductId(),
        AlertType.EXPIRING,
        "lot-" + lot.getLotId(),
        expiringMessage(name, lot, today));
  }

  /** Daily check: lots enter the 30 day window as time goes by, without any new event. */
  @Transactional
  public int checkExpiringLots() {
    var lots =
        lotRepository.findAllWithUnitsExpiringUntil(
            calendar.today().plusDays(EXPIRATION_WINDOW_DAYS));
    lots.forEach(this::raiseExpiringIfDue);
    return lots.size();
  }

  @Transactional
  public void markRead(UUID storeId, UUID alertId) {
    Alert alert =
        alertRepository
            .findByIdAndStoreId(alertId, storeId)
            .orElseThrow(
                () -> new ResourceNotFoundException("ALERT_NOT_FOUND", "No encontramos el aviso"));
    alert.markRead(calendar.now());
  }

  private void raise(
      UUID storeId, UUID productId, AlertType type, String episodeKey, String message) {
    if (alertRepository.exists(storeId, productId, type, episodeKey)) {
      return;
    }
    alertRepository.save(new Alert(storeId, productId, type, episodeKey, message, calendar.now()));
  }

  static String lowStockMessage(ProductMetrics product) {
    int stock = product.getStock();
    if (stock == 0) {
      return product.displayName() + " se agotó";
    }
    return product.displayName()
        + " se está acabando: "
        + (stock == 1 ? "queda 1" : "quedan " + stock);
  }

  static String expiringMessage(String productName, TrackedLot lot, LocalDate today) {
    int units = lot.getRemainingQuantity();
    boolean one = units == 1;
    String subject = units + (one ? " unidad de " : " unidades de ") + productName;
    long days = ChronoUnit.DAYS.between(today, lot.getExpiresOn());
    String verb = one ? " vence" : " vencen";
    if (days < 0) {
      return subject + (one ? " ya venció" : " ya vencieron");
    }
    if (days == 0) {
      return subject + verb + " hoy";
    }
    if (days == 1) {
      return subject + verb + " mañana";
    }
    return subject + verb + " en " + days + " días";
  }
}
