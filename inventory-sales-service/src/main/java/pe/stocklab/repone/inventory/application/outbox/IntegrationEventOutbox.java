package pe.stocklab.repone.inventory.application.outbox;

import java.util.UUID;
import pe.stocklab.repone.shared.events.EventEnvelope;

/**
 * Port of the transactional outbox (Iteration 3, QA07). Events are stored in the same transaction
 * as the sale and the stock, and a publisher sends them to RabbitMQ afterwards.
 */
public interface IntegrationEventOutbox {

  void append(UUID aggregateId, EventEnvelope<?> event);
}
