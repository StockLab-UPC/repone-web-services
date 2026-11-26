package pe.stocklab.repone.shared.messaging;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.amqp.RabbitAutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.autoconfigure.jackson.JacksonAutoConfiguration;
import org.springframework.boot.autoconfigure.jdbc.JdbcTemplateAutoConfiguration;
import org.springframework.boot.autoconfigure.transaction.TransactionAutoConfiguration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * Outbox writer, outbox publisher and idempotent consumer support for the services that use
 * PostgreSQL and RabbitMQ. The publisher only starts with repone.messaging.outbox.enabled=true.
 */
@AutoConfiguration(
    after = {
      JacksonAutoConfiguration.class,
      JdbcTemplateAutoConfiguration.class,
      TransactionAutoConfiguration.class,
      RabbitAutoConfiguration.class
    })
@ConditionalOnClass(JdbcTemplate.class)
@EnableConfigurationProperties(MessagingProperties.class)
public class SharedMessagingAutoConfiguration {

  @Bean
  @ConditionalOnMissingBean
  public IntegrationEventReader integrationEventReader(ObjectMapper objectMapper) {
    return new IntegrationEventReader(objectMapper);
  }

  @Bean
  @ConditionalOnBean(JdbcTemplate.class)
  @ConditionalOnMissingBean(OutboxWriter.class)
  public OutboxWriter outboxWriter(JdbcTemplate jdbcTemplate, ObjectMapper objectMapper) {
    return new JdbcOutboxWriter(jdbcTemplate, objectMapper);
  }

  @Bean
  @ConditionalOnBean(JdbcTemplate.class)
  @ConditionalOnMissingBean
  public ProcessedEvents processedEvents(JdbcTemplate jdbcTemplate) {
    return new ProcessedEvents(jdbcTemplate);
  }

  @Configuration(proxyBeanMethods = false)
  @ConditionalOnClass(RabbitTemplate.class)
  @ConditionalOnProperty(prefix = "repone.messaging", name = "exchange")
  static class ProducerConfiguration {

    /** Declared by the producer so its events always have a destination. */
    @Bean
    TopicExchange integrationEventsExchange(MessagingProperties properties) {
      return new TopicExchange(properties.exchange(), true, false);
    }

    @Bean
    @ConditionalOnBean({JdbcTemplate.class, RabbitTemplate.class})
    @ConditionalOnProperty(
        prefix = "repone.messaging.outbox",
        name = "enabled",
        havingValue = "true")
    OutboxPublisher outboxPublisher(
        JdbcTemplate jdbcTemplate,
        TransactionTemplate transactionTemplate,
        RabbitTemplate rabbitTemplate,
        MessagingProperties properties) {
      return new OutboxPublisher(jdbcTemplate, transactionTemplate, rabbitTemplate, properties);
    }
  }
}
