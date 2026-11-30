package dk.via.pro3.listener;

import dk.via.pro3.messaging.Events;
import dk.via.pro3.service.CuttingService;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("station2")
public class Station2Listener {

  private final CuttingService cuttingService;

  public Station2Listener(CuttingService cuttingService) {
    this.cuttingService = cuttingService;
  }

  @RabbitListener(queues = "station2.animals")
  public void receiveAnimal(Events.AnimalRegistered event) {
    cuttingService.registerKnownAnimal(event);
  }
}