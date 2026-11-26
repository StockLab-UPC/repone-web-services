package pe.stocklab.repone.shared.messaging;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.sql.Timestamp;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import pe.stocklab.repone.shared.events.EventEnvelope;

/** Writes events into the outbox table of the service (id, aggregate_id, event_type, payload...). */
public class JdbcOutboxWriter implements OutboxWriter {

  private static final String INSERT =
      "INSERT INTO outbox (id, aggregate_id, event_type, payload, occurred_at, attempts)"
          + " VALUES (?, ?, ?, CAST(? AS jsonb), ?, 0)";

  private final JdbcTemplate jdbcTemplate;
  private final ObjectMapper objectMapper;

  public JdbcOutboxWriter(JdbcTemplate jdbcTemplate, ObjectMapper objectMapper) {
    this.jdbcTemplate = jdbcTemplate;
    this.objectMapper = objectMapper;
  }

  /** MANDATORY: an event can only be stored together with the change that produced it. */
  @Override
  @Transactional(propagation = Propagation.MANDATORY)
  public void append(UUID aggregateId, EventEnvelope<?> event) {
    try {
      jdbcTemplate.update(
          INSERT,
          event.eventId(),
          aggregateId,
          event.eventType(),
          objectMapper.writeValueAsString(event),
          Timestamp.from(event.occurredAt()));
    } catch (JsonProcessingException e) {
      throw new IllegalStateException("Could not serialize event " + event.eventType(), e);
    }
  }
}
