package pe.stocklab.repone.replenishment.acceptance;

import io.cucumber.spring.CucumberContextConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;

/**
 * Starts the service on a random port against a real PostgreSQL running in Docker. RabbitMQ is
 * not needed: the steps hand the events to the same application class the listener uses, and the
 * outbox publisher is off, so the events stay in the outbox table where the steps check them.
 */
@CucumberContextConfiguration
@SpringBootTest(
    webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
    properties = {
      "repone.security.jwt.secret=acceptance-test-secret-with-32-characters",
      "repone.messaging.outbox.enabled=false",
      "spring.rabbitmq.listener.simple.auto-startup=false"
    })
public class CucumberSpringConfiguration {

  static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>("postgres:16-alpine");

  static {
    POSTGRES.start();
  }

  @DynamicPropertySource
  static void databaseProperties(DynamicPropertyRegistry registry) {
    registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
    registry.add("spring.datasource.username", POSTGRES::getUsername);
    registry.add("spring.datasource.password", POSTGRES::getPassword);
  }
}
