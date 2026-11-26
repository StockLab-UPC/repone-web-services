package pe.stocklab.repone.inventory.domain.repositories;

import java.util.List;
import pe.stocklab.repone.inventory.domain.model.entities.StockMovement;

public interface StockMovementRepository {

  void saveAll(List<StockMovement> movements);
}
