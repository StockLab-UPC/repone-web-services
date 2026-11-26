package pe.stocklab.repone.analytics.infrastructure.messaging;

import java.nio.charset.StandardCharsets;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import pe.stocklab.repone.analytics.application.eventhandlers.RotationEventHandler;

/** Adapter from the queue of this service to the application handler. */
@Component
class RabbitIntegrationEventConsumer {

  static final String QUEUE = "analytics.events";

  private final RotationEventHandler handler;

  RabbitIntegrationEventConsumer(RotationEventHandler handler) {
    this.handler = handler;
  }

  @RabbitListener(queues = QUEUE)
  void onMessage(Message message) {
    handler.handle(new String(message.getBody(), StandardCharsets.UTF_8));
  }
}
