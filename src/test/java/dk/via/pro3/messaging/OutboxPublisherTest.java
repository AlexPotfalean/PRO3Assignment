package dk.via.pro3.messaging;

import org.junit.jupiter.api.Test;
import org.springframework.amqp.AmqpConnectException;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

import java.io.IOException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class OutboxPublisherTest {

  private final OutboxRepository repository = mock(OutboxRepository.class);
  private final RabbitTemplate rabbit = mock(RabbitTemplate.class);
  private final OutboxPublisher publisher = new OutboxPublisher(repository, rabbit);

  @Test
  void sendsAndMarksMessagesWhenBrokerIsUp() {
    OutboxMessage m1 = new OutboxMessage(Messaging.PART_REGISTERED, "{}");
    OutboxMessage m2 = new OutboxMessage(Messaging.PART_REGISTERED, "{}");
    when(repository.findTop50BySentFalseOrderByIdAsc()).thenReturn(List.of(m1, m2));

    publisher.publishPending();

    assertTrue(m1.isSent());
    assertTrue(m2.isSent());
    verify(rabbit, times(2)).send(eq(Messaging.EXCHANGE), eq(Messaging.PART_REGISTERED), any(Message.class));
  }

  @Test
  void keepsMessagesInTheOutboxWhenBrokerIsDown() {
    OutboxMessage m1 = new OutboxMessage(Messaging.PART_REGISTERED, "{}");
    when(repository.findTop50BySentFalseOrderByIdAsc()).thenReturn(List.of(m1));
    doThrow(new AmqpConnectException(new IOException("network down")))
        .when(rabbit).send(anyString(), anyString(), any(Message.class));

    publisher.publishPending(); // must not throw

    assertFalse(m1.isSent());
    verify(repository, never()).save(any(OutboxMessage.class));
  }
}