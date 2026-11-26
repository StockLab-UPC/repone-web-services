package pe.stocklab.repone.replenishment.infrastructure.messaging;

import java.nio.charset.StandardCharsets;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import pe.stocklab.repone.replenishment.application.eventhandlers.IntegrationEventDispatcher;

/**
 * RabbitMQ adapter: the queue is bound to repone.inventory and to the supplier events in
 * infrastructure/rabbitmq/definitions.json. It only hands the JSON to the application layer.
 */
@Component
class ReplenishmentEventsListener {

  private final IntegrationEventDispatcher dispatcher;

  ReplenishmentEventsListener(IntegrationEventDispatcher dispatcher) {
    this.dispatcher = dispatcher;
  }

  @RabbitListener(queues = "${repone.messaging.consumer-queue}")
  void onMessage(Message message) {
    dispatcher.handle(new String(message.getBody(), StandardCharsets.UTF_8));
  }
}
