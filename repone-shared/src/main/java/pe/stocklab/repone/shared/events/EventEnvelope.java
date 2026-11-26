package pe.stocklab.repone.shared.events;

import java.time.Instant;
import java.util.UUID;

/**
 * Common envelope of the integration events published through the outbox.
 *
 * @param eventId unique id that consumers store in processed_events to stay idempotent
 * @param schemaVersion version of the payload, so consumers can evolve independently
 */
public record EventEnvelope<T>(
    UUID eventId,
    int schemaVersion,
    String eventType,
    UUID storeId,
    Instant occurredAt,
    T payload) {

  public static final int CURRENT_SCHEMA_VERSION = 1;

  public static <T> EventEnvelope<T> of(String eventType, UUID storeId, T payload) {
    return new EventEnvelope<>(
        UUID.randomUUID(), CURRENT_SCHEMA_VERSION, eventType, storeId, Instant.now(), payload);
  }
}
