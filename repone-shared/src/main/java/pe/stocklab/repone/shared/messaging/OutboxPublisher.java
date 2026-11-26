package pe.stocklab.repone.shared.messaging;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageBuilder;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.context.SmartLifecycle;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * Sends the pending rows of the outbox table to the topic exchange of the service, in the order
 * they happened, using the event type as routing key. Delivery is at least once: consumers
 * deduplicate with {@link ProcessedEvents}.
 */
public class OutboxPublisher implements SmartLifecycle {

  private static final Logger log = LoggerFactory.getLogger(OutboxPublisher.class);
  private static final long CONFIRM_TIMEOUT_MS = 5_000;
  private static final String SELECT_PENDING =
      "SELECT id, event_type, payload::text AS payload FROM outbox WHERE published_at IS NULL"
          + " ORDER BY occurred_at LIMIT ? FOR UPDATE SKIP LOCKED";

  private final JdbcTemplate jdbcTemplate;
  private final TransactionTemplate transactionTemplate;
  private final RabbitTemplate rabbitTemplate;
  private final String exchange;
  private final Duration interval;
  private final int batchSize;
  private ScheduledExecutorService executor;

  public OutboxPublisher(
      JdbcTemplate jdbcTemplate,
      TransactionTemplate transactionTemplate,
      RabbitTemplate rabbitTemplate,
      MessagingProperties properties) {
    if (properties.exchange() == null || properties.exchange().isBlank()) {
      throw new IllegalStateException("repone.messaging.exchange is required to publish events");
    }
    this.jdbcTemplate = jdbcTemplate;
    this.transactionTemplate = transactionTemplate;
    this.rabbitTemplate = rabbitTemplate;
    this.exchange = properties.exchange();
    this.interval = properties.outbox().publishInterval();
    this.batchSize = properties.outbox().batchSize();
  }

  /** Publishes one batch and returns how many events reached the broker. */
  public int publishPending() {
    Integer sent =
        transactionTemplate.execute(
            status -> {
              List<PendingEvent> pending =
                  jdbcTemplate.query(
                      SELECT_PENDING,
                      (rs, row) ->
                          new PendingEvent(
                              rs.getObject("id", UUID.class),
                              rs.getString("event_type"),
                              rs.getString("payload")),
                      batchSize);
              int count = 0;
              for (PendingEvent event : pending) {
                try {
                  send(event);
                } catch (AmqpException | IllegalStateException e) {
                  // Keep the order: the next poll starts again from this event.
                  jdbcTemplate.update(
                      "UPDATE outbox SET attempts = attempts + 1 WHERE id = ?", event.id());
                  log.warn(
                      "Could not publish event {} ({}): {}", event.id(), event.type(),
                      e.getMessage());
                  break;
                }
                jdbcTemplate.update(
                    "UPDATE outbox SET published_at = now(), attempts = attempts + 1 WHERE id = ?",
                    event.id());
                count++;
              }
              return count;
            });
    return sent == null ? 0 : sent;
  }

  private void send(PendingEvent event) {
    Message message =
        MessageBuilder.withBody(event.payload().getBytes(StandardCharsets.UTF_8))
            .setContentType(MessageProperties.CONTENT_TYPE_JSON)
            .setContentEncoding(StandardCharsets.UTF_8.name())
            .setMessageId(event.id().toString())
            .setType(event.type())
            .build();
    if (rabbitTemplate.getConnectionFactory().isSimplePublisherConfirms()) {
      rabbitTemplate.invoke(
          operations -> {
            operations.send(exchange, event.type(), message);
            operations.waitForConfirmsOrDie(CONFIRM_TIMEOUT_MS);
            return null;
          });
    } else {
      rabbitTemplate.send(exchange, event.type(), message);
    }
  }

  @Override
  public synchronized void start() {
    executor =
        Executors.newSingleThreadScheduledExecutor(
            runnable -> {
              Thread thread = new Thread(runnable, "outbox-publisher");
              thread.setDaemon(true);
              return thread;
            });
    executor.scheduleWithFixedDelay(
        this::publishSafely, interval.toMillis(), interval.toMillis(), TimeUnit.MILLISECONDS);
  }

  private void publishSafely() {
    try {
      publishPending();
    } catch (RuntimeException e) {
      log.warn("Outbox publisher poll failed: {}", e.getMessage());
    }
  }

  @Override
  public synchronized void stop() {
    if (executor != null) {
      executor.shutdownNow();
      executor = null;
    }
  }

  @Override
  public synchronized boolean isRunning() {
    return executor != null;
  }

  private record PendingEvent(UUID id, String type, String payload) {}
}
