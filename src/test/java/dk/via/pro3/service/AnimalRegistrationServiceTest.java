package dk.via.pro3.service;

import dk.via.pro3.messaging.Messaging;
import dk.via.pro3.messaging.OutboxMessage;
import dk.via.pro3.messaging.OutboxRepository;
import dk.via.pro3.model.Animal;
import dk.via.pro3.repository.AnimalRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("station1")
class AnimalRegistrationServiceTest {

  @Autowired private AnimalRegistrationService service;
  @Autowired private AnimalRepository animalRepository;
  @Autowired private OutboxRepository outboxRepository;

  @BeforeEach
  void setUp() {
    animalRepository.deleteAll();
    outboxRepository.deleteAll();
  }

  @Test
  void registeringAnAnimalStoresItAndQueuesAnEvent() {
    service.registerAnimal(new Animal("A-1", 300, LocalDate.now(), "GreenValley"));

    assertTrue(animalRepository.existsById("A-1"));
    List<OutboxMessage> events = outboxRepository.findAll();
    assertEquals(1, events.size());
    assertEquals(Messaging.ANIMAL_REGISTERED, events.get(0).getRoutingKey());
  }

  @Test
  void duplicateRegistrationNumberIsRejected() {
    service.registerAnimal(new Animal("A-1", 300, LocalDate.now(), "GreenValley"));
    assertThrows(IllegalStateException.class,
        () -> service.registerAnimal(new Animal("A-1", 310, LocalDate.now(), "Other")));
    assertEquals(1, outboxRepository.count());
  }

  @Test
  void invalidDataIsRejected() {
    assertThrows(IllegalArgumentException.class,
        () -> service.registerAnimal(new Animal("", 300, LocalDate.now(), "Farm")));
    assertThrows(IllegalArgumentException.class,
        () -> service.registerAnimal(new Animal("A-2", 0, LocalDate.now(), "Farm")));
    assertThrows(IllegalArgumentException.class,
        () -> service.registerAnimal(new Animal("A-3", 300, LocalDate.now(), " ")));
  }

  @Test
  void findsAnimalsByDateAndOrigin() {
    LocalDate day = LocalDate.of(2026, 11, 1);
    service.registerAnimal(new Animal("A-1", 300, day, "GreenValley"));
    service.registerAnimal(new Animal("A-2", 310, day.plusDays(1), "GreenValley"));
    service.registerAnimal(new Animal("A-3", 320, day, "OtherFarm"));

    assertEquals(2, service.getAnimalsByDate(day).size());
    assertEquals(2, service.getAnimalsByOrigin("GreenValley").size());
    assertTrue(service.getAnimalByRegistrationNumber("A-3").isPresent());
  }
}