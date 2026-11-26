package pe.stocklab.repone.inventory.infrastructure.messaging.outbox;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

interface SpringDataOutboxRepository extends JpaRepository<OutboxMessage, UUID> {}
