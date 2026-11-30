package dk.via.pro3;

import dk.via.pro3.messaging.Events;
import dk.via.pro3.messaging.Messaging;
import dk.via.pro3.messaging.OutboxMessage;
import dk.via.pro3.messaging.OutboxRepository;
import dk.via.pro3.model.Animal;
import dk.via.pro3.model.Product;
import dk.via.pro3.repository.AnimalPartRepository;
import dk.via.pro3.repository.AnimalRepository;
import dk.via.pro3.repository.PackablePartRepository;
import dk.via.pro3.repository.PartRecordRepository;
import dk.via.pro3.repository.ProductRecordRepository;
import dk.via.pro3.repository.ProductRepository;
import dk.via.pro3.repository.TrayRepository;
import dk.via.pro3.service.AnimalRegistrationService;
import dk.via.pro3.service.CuttingService;
import dk.via.pro3.service.PackingService;
import dk.via.pro3.service.RecallService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:postgresql://localhost:5432/e2e",
    "outbox.poll-interval-ms=3600000",
    "spring.rabbitmq.listener.simple.auto-startup=false",
    "spring.grpc.server.port=0"})
@ActiveProfiles({"station1", "station2", "station3", "recall"})
class FullSystemFlowTest {

  @Autowired private AnimalRegistrationService station1;
  @Autowired private CuttingService station2;
  @Autowired private PackingService station3;
  @Autowired private RecallService recall;
  @Autowired private OutboxRepository outbox;
  @Autowired private ObjectMapper mapper;

  @Autowired private ProductRecordRepository productRecords;
  @Autowired private PartRecordRepository partRecords;
  @Autowired private ProductRepository products;
  @Autowired private PackablePartRepository packableParts;
  @Autowired private AnimalPartRepository animalParts;
  @Autowired private TrayRepository trays;
  @Autowired private AnimalRepository animals;

  @BeforeEach
  void clean() {
    productRecords.deleteAll();
    partRecords.deleteAll();
    products.deleteAll();
    packableParts.deleteAll();
    animalParts.deleteAll();
    trays.deleteAll();
    animals.deleteAll();
    outbox.deleteAll();
  }

  /** Plays the role of RabbitMQ: delivers every stored event to its subscribers. */
  private void deliverEvents() {
    for (OutboxMessage stored : outbox.findTop50BySentFalseOrderByIdAsc()) {
      switch (stored.getRoutingKey()) {
        case Messaging.ANIMAL_REGISTERED ->
            station2.registerKnownAnimal(mapper.readValue(stored.getPayload(), Events.AnimalRegistered.class));
        case Messaging.PART_REGISTERED -> {
          Events.PartRegistered event = mapper.readValue(stored.getPayload(), Events.PartRegistered.class);
          station3.ingestPart(event);
          recall.recordPart(event);
        }
        case Messaging.PRODUCT_CREATED ->
            recall.recordProduct(mapper.readValue(stored.getPayload(), Events.ProductCreated.class));
        default -> throw new AssertionError("Unexpected routing key " + stored.getRoutingKey());
      }
      stored.markSent();
      outbox.save(stored);
    }
  }

  @Test
  void fromArrivingAnimalToRecall() {
    // Station 1
    station1.registerAnimal(new Animal("DK-1", 300, LocalDate.now(), "GreenValley"));
    station1.registerAnimal(new Animal("DK-2", 310, LocalDate.now(), "GreenValley"));
    station1.registerAnimal(new Animal("DK-3", 320, LocalDate.now(), "OtherFarm"));
    deliverEvents();

    // Station 2: DK-1 and DK-2 legs share a tray, DK-3 only delivers a loin
    station2.registerPart("DK-1", "LEG", 20);
    station2.registerPart("DK-2", "LEG", 22);
    station2.registerPart("DK-3", "LOIN", 10);
    deliverEvents();

    // Station 3
    Product pack = station3.packSameParts("LEG", 2);
    deliverEvents();

    // Recall
    assertEquals(Set.of("DK-1", "DK-2"), Set.copyOf(recall.getAnimalsForProduct(pack.getId())));
    assertEquals(List.of(pack.getId()), recall.getProductsForAnimal("DK-1"));
    assertEquals(List.of(pack.getId()), recall.getProductsForAnimal("DK-2"));
    assertTrue(recall.getProductsForAnimal("DK-3").isEmpty(), "DK-3 is in no product");
    assertTrue(recall.getProductsForAnimal("UNKNOWN").isEmpty());
  }
}