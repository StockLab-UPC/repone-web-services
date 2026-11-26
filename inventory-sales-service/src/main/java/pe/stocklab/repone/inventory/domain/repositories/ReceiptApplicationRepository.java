package pe.stocklab.repone.inventory.domain.repositories;

import java.util.UUID;
import pe.stocklab.repone.inventory.domain.model.entities.ReceiptApplication;

public interface ReceiptApplicationRepository {

  boolean existsByReceiptId(UUID receiptId);

  void save(ReceiptApplication application);
}
