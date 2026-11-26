package pe.stocklab.repone.inventory.infrastructure.messaging.outbox;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.UUID;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import pe.stocklab.repone.inventory.application.outbox.IntegrationEventOutbox;
import pe.stocklab.repone.shared.events.EventEnvelope;

@Component
class JpaIntegrationEventOutbox implements IntegrationEventOutbox {

  private final SpringDataOutboxRepository repository;
  private final ObjectMapper objectMapper;

  JpaIntegrationEventOutbox(SpringDataOutboxRepository repository, ObjectMapper objectMapper) {
    this.repository = repository;
    this.objectMapper = objectMapper;
  }

  /** MANDATORY: an event can only be stored together with the change that produced it. */
  @Override
  @Transactional(propagation = Propagation.MANDATORY)
  public void append(UUID aggregateId, EventEnvelope<?> event) {
    try {
      repository.save(
          new OutboxMessage(
              event.eventId(),
              aggregateId,
              event.eventType(),
              objectMapper.writeValueAsString(event),
              event.occurredAt()));
    } catch (JsonProcessingException e) {
      throw new IllegalStateException("Could not serialize event " + event.eventType(), e);
    }
  }
}
