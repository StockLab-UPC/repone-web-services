package pe.stocklab.repone.inventory.infrastructure.messaging.rabbitmq;

import java.nio.charset.StandardCharsets;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import pe.stocklab.repone.inventory.application.eventhandlers.IntegrationEventHandler;

/** RabbitMQ adapter: hands every message of the service queue to the application handler. */
@Component
class IntegrationEventListener {

  private final IntegrationEventHandler handler;

  IntegrationEventListener(IntegrationEventHandler handler) {
    this.handler = handler;
  }

  @RabbitListener(queues = "${repone.messaging.queue}")
  void onMessage(Message message) {
    handler.handle(new String(message.getBody(), StandardCharsets.UTF_8));
  }
}
