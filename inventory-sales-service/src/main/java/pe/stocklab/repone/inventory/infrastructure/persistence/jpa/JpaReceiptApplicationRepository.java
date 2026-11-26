package pe.stocklab.repone.inventory.infrastructure.persistence.jpa;

import java.util.UUID;
import org.springframework.stereotype.Repository;
import pe.stocklab.repone.inventory.domain.model.entities.ReceiptApplication;
import pe.stocklab.repone.inventory.domain.repositories.ReceiptApplicationRepository;

@Repository
class JpaReceiptApplicationRepository implements ReceiptApplicationRepository {

  private final SpringDataReceiptApplicationRepository repository;

  JpaReceiptApplicationRepository(SpringDataReceiptApplicationRepository repository) {
    this.repository = repository;
  }

  @Override
  public boolean existsByReceiptId(UUID receiptId) {
    return repository.existsById(receiptId);
  }

  @Override
  public void save(ReceiptApplication application) {
    // Flush now so two deliveries of the same receipt cannot both pass the check.
    repository.saveAndFlush(application);
  }
}
