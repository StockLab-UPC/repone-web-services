package pe.stocklab.repone.supplier.infrastructure.messaging;

import java.nio.charset.StandardCharsets;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import pe.stocklab.repone.supplier.application.eventhandlers.DistributionEventHandler;

/** Adapter from the queue of this service to the application handler. */
@Component
class RabbitIntegrationEventConsumer {

  static final String QUEUE = "supplier-distribution.events";

  private final DistributionEventHandler handler;

  RabbitIntegrationEventConsumer(DistributionEventHandler handler) {
    this.handler = handler;
  }

  @RabbitListener(queues = QUEUE)
  void onMessage(Message message) {
    handler.handle(new String(message.getBody(), StandardCharsets.UTF_8));
  }
}
