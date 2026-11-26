package pe.stocklab.repone.inventory.infrastructure.persistence.jpa;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import pe.stocklab.repone.inventory.domain.model.entities.ReceiptApplication;

interface SpringDataReceiptApplicationRepository
    extends JpaRepository<ReceiptApplication, UUID> {}
