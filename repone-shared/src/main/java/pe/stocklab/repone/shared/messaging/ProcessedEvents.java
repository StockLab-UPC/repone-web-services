package pe.stocklab.repone.shared.messaging;

import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * Idempotent Consumer: remembers the event ids already applied in the processed_events table. It
 * must run in the same transaction that updates the projection, so both commit or neither does.
 */
public class ProcessedEvents {

  private static final String INSERT =
      "INSERT INTO processed_events (event_id, event_type, processed_at) VALUES (?, ?, now())"
          + " ON CONFLICT (event_id) DO NOTHING";

  private final JdbcTemplate jdbcTemplate;

  public ProcessedEvents(JdbcTemplate jdbcTemplate) {
    this.jdbcTemplate = jdbcTemplate;
  }

  /** Returns true the first time an event is seen and false for a repeated delivery. */
  @Transactional(propagation = Propagation.MANDATORY)
  public boolean markProcessed(UUID eventId, String eventType) {
    return jdbcTemplate.update(INSERT, eventId, eventType) == 1;
  }
}
