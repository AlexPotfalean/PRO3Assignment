package dk.via.pro3.service;

import dk.via.pro3.messaging.Events;
import dk.via.pro3.messaging.OutboxRepository;
import dk.via.pro3.model.AnimalPart;
import dk.via.pro3.repository.AnimalPartRepository;
import dk.via.pro3.repository.AnimalRepository;
import dk.via.pro3.repository.TrayRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("station2")
class CuttingServiceTest {

  @Autowired private CuttingService cutting;
  @Autowired private AnimalPartRepository partRepository;
  @Autowired private TrayRepository trayRepository;
  @Autowired private AnimalRepository animalRepository;
  @Autowired private OutboxRepository outboxRepository;

  @BeforeEach
  void setUp() {
    partRepository.deleteAll();
    trayRepository.deleteAll();
    animalRepository.deleteAll();
    outboxRepository.deleteAll();
    cutting.registerKnownAnimal(new Events.AnimalRegistered("A-1", 300, LocalDate.now(), "Farm"));
  }

  @Test
  void partsFillATrayThenANewTrayIsOpened() {
    AnimalPart p1 = cutting.registerPart("A-1", "leg", 30);  // tray capacity is 50 kg
    AnimalPart p2 = cutting.registerPart("A-1", "LEG", 15);  // 45 kg, same tray
    AnimalPart p3 = cutting.registerPart("A-1", "LEG", 10);  // would be 55 kg, new tray

    assertEquals(p1.getTrayId(), p2.getTrayId());
    assertNotEquals(p1.getTrayId(), p3.getTrayId());
    assertEquals(45.0, cutting.getTray(p1.getTrayId()).orElseThrow().getCurrentWeight(), 0.001);
    assertEquals(3, outboxRepository.count()); // one event per part
  }

  @Test
  void aTrayHoldsOnlyOnePartType() {
    AnimalPart leg = cutting.registerPart("A-1", "LEG", 5);
    AnimalPart loin = cutting.registerPart("A-1", "LOIN", 5);
    assertNotEquals(leg.getTrayId(), loin.getTrayId());
  }

  @Test
  void knownAnimalEventIsIdempotent() {
    cutting.registerKnownAnimal(new Events.AnimalRegistered("A-1", 300, LocalDate.now(), "Farm"));
    assertEquals(1, animalRepository.count());
  }

  @Test
  void rejectsUnknownAnimalAndBadWeights() {
    assertThrows(IllegalStateException.class, () -> cutting.registerPart("UNKNOWN", "LEG", 5));
    assertThrows(IllegalArgumentException.class, () -> cutting.registerPart("A-1", "LEG", 0));
    assertThrows(IllegalArgumentException.class, () -> cutting.registerPart("A-1", "LEG", 500));
    assertThrows(IllegalArgumentException.class, () -> cutting.registerPart("A-1", " ", 5));
  }
}