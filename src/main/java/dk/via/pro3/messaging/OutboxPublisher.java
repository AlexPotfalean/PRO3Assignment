package dk.via.pro3.messaging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageBuilder;
import org.springframework.amqp.core.MessageDeliveryMode;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;

/** Forwards stored events to the broker whenever it is reachable. */
@Component
public class OutboxPublisher {

  private static final Logger LOGGER = LoggerFactory.getLogger(OutboxPublisher.class);

  private final OutboxRepository repository;
  private final RabbitTemplate rabbitTemplate;

  public OutboxPublisher(OutboxRepository repository, RabbitTemplate rabbitTemplate) {
    this.repository = repository;
    this.rabbitTemplate = rabbitTemplate;
  }

  @Scheduled(fixedDelayString = "${outbox.poll-interval-ms:2000}",
      initialDelayString = "${outbox.poll-interval-ms:2000}")
  public void publishPending() {
    for (OutboxMessage stored : repository.findTop50BySentFalseOrderByIdAsc()) {
      Message message = MessageBuilder.withBody(stored.getPayload().getBytes(StandardCharsets.UTF_8))
          .setContentType(MessageProperties.CONTENT_TYPE_JSON)
          .setContentEncoding(StandardCharsets.UTF_8.name())
          .setDeliveryMode(MessageDeliveryMode.PERSISTENT)
          .build();
      try {
        rabbitTemplate.send(Messaging.EXCHANGE, stored.getRoutingKey(), message);
      } catch (AmqpException e) {
        LOGGER.warn("Broker not reachable, events stay in the outbox: {}", e.getMessage());
        return; // keep the order, try again on the next tick
      }
      stored.markSent();
      repository.save(stored);
    }
  }
}