package pe.stocklab.repone.analytics.domain.repositories;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import pe.stocklab.repone.analytics.domain.model.views.ProductSalesSnapshot;

public interface RotationRepository {

  /**
   * Products currently assigned to the supplier in the stores that authorized it, with what each
   * one sold between from and to (both included).
   */
  List<ProductSalesSnapshot> findSupplierSnapshots(UUID supplierId, LocalDate from, LocalDate to);
}
