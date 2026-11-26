package pe.stocklab.repone.shared.messaging;

import java.util.UUID;
import pe.stocklab.repone.shared.events.EventEnvelope;

/**
 * Port of the transactional outbox (Iteration 3, QA07). An event is stored in the same transaction
 * as the change that produced it; {@link OutboxPublisher} sends it to RabbitMQ afterwards.
 */
public interface OutboxWriter {

  void append(UUID aggregateId, EventEnvelope<?> event);
}
