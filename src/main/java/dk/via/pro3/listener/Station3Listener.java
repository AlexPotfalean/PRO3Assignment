package dk.via.pro3.listener;

import dk.via.pro3.messaging.Events;
import dk.via.pro3.service.PackingService;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("station3")
public class Station3Listener {

  private final PackingService packingService;

  public Station3Listener(PackingService packingService) {
    this.packingService = packingService;
  }

  @RabbitListener(queues = "station3.parts")
  public void receivePart(Events.PartRegistered event) {
    packingService.ingestPart(event);
  }
}