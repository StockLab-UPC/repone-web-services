package pe.stocklab.repone.shared.messaging;

import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Messaging settings of a microservice.
 *
 * @param exchange topic exchange where this service publishes its integration events
 * @param outbox settings of the outbox publisher
 */
@ConfigurationProperties(prefix = "repone.messaging")
public record MessagingProperties(String exchange, Outbox outbox) {

  public MessagingProperties {
    outbox = outbox == null ? new Outbox(false, null, 0) : outbox;
  }

  /**
   * @param enabled whether pending rows of the outbox table are sent to RabbitMQ
   * @param publishInterval pause between two polls of the outbox table
   * @param batchSize maximum number of events sent per poll
   */
  public record Outbox(boolean enabled, Duration publishInterval, int batchSize) {

    public Outbox {
      publishInterval = publishInterval == null ? Duration.ofSeconds(1) : publishInterval;
      batchSize = batchSize <= 0 ? 100 : batchSize;
    }
  }
}
