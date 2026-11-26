package pe.stocklab.repone.shared.messaging;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Instant;
import java.util.UUID;
import pe.stocklab.repone.shared.events.EventEnvelope;

/**
 * Tolerant reader of the {@link EventEnvelope} JSON received from RabbitMQ. Each consumer maps the
 * payload to its own record, so unknown fields added by the producer do not break it.
 */
public class IntegrationEventReader {

  private final ObjectMapper objectMapper;

  public IntegrationEventReader(ObjectMapper objectMapper) {
    this.objectMapper =
        objectMapper.copy().disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);
  }

  public EventEnvelope<JsonNode> read(String json) {
    try {
      JsonNode root = objectMapper.readTree(json);
      return new EventEnvelope<>(
          UUID.fromString(root.path("eventId").asText()),
          root.path("schemaVersion").asInt(EventEnvelope.CURRENT_SCHEMA_VERSION),
          root.path("eventType").asText(),
          root.hasNonNull("storeId") ? UUID.fromString(root.path("storeId").asText()) : null,
          Instant.parse(root.path("occurredAt").asText()),
          root.path("payload"));
    } catch (JsonProcessingException | IllegalArgumentException e) {
      throw new IllegalArgumentException("The message is not a valid integration event", e);
    }
  }

  public <T> T payload(EventEnvelope<JsonNode> event, Class<T> type) {
    try {
      return objectMapper.treeToValue(event.payload(), type);
    } catch (JsonProcessingException e) {
      throw new IllegalArgumentException(
          "The payload of " + event.eventType() + " does not match " + type.getSimpleName(), e);
    }
  }
}
