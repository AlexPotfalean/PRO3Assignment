package dk.via.pro3.listener;

import dk.via.pro3.messaging.Events;
import dk.via.pro3.service.RecallService;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("recall")
public class RecallListener {

  private final RecallService recallService;

  public RecallListener(RecallService recallService) {
    this.recallService = recallService;
  }

  @RabbitListener(queues = "recall.parts")
  public void receivePart(Events.PartRegistered event) {
    recallService.recordPart(event);
  }

  @RabbitListener(queues = "recall.products")
  public void receiveProduct(Events.ProductCreated event) {
    recallService.recordProduct(event);
  }
}