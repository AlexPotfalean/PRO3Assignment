package dk.via.pro3.service;

import dk.via.pro3.messaging.Events;
import dk.via.pro3.messaging.OutboxRepository;
import dk.via.pro3.model.Product;
import dk.via.pro3.repository.PackablePartRepository;
import dk.via.pro3.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(properties = "station3.half-animal-parts=LEG,LOIN")
@ActiveProfiles("station3")
class PackingServiceTest {

  @Autowired private PackingService packing;
  @Autowired private PackablePartRepository partRepository;
  @Autowired private ProductRepository productRepository;
  @Autowired private OutboxRepository outboxRepository;

  @BeforeEach
  void setUp() {
    productRepository.deleteAll();
    partRepository.deleteAll();
    outboxRepository.deleteAll();
    packing.ingestPart(new Events.PartRegistered(1, "A-1", "LEG", 20, 5));
    packing.ingestPart(new Events.PartRegistered(2, "A-2", "LOIN", 10, 6));
    packing.ingestPart(new Events.PartRegistered(3, "A-3", "LEG", 20, 7));
  }

  @Test
  void packOfSameParts_referencesTheirTrays() {
    Product pack = packing.packSameParts("LEG", 2);

    assertEquals("PACK", pack.getProductType());
    assertEquals(Set.of(5L, 7L), pack.getTrayIds());
    assertEquals(1, outboxRepository.count());
    assertThrows(IllegalStateException.class, () -> packing.packSameParts("LEG", 1)); // all packed
  }

  @Test
  void halfAnimal_hasOneOfEachExpectedPart_fromDifferentAnimals() {
    Product half = packing.packHalfAnimal();

    assertEquals("HALF_ANIMAL", half.getProductType());
    assertEquals(Set.of(5L, 6L), half.getTrayIds()); // LEG from tray 5, LOIN from tray 6
    assertThrows(IllegalStateException.class, () -> packing.packHalfAnimal()); // no LOIN left
  }

  @Test
  void ingestIsIdempotent() {
    packing.ingestPart(new Events.PartRegistered(1, "A-1", "LEG", 20, 5)); // redelivered
    assertEquals(3, partRepository.count());
  }

  @Test
  void rejectsBadRequests() {
    assertThrows(IllegalArgumentException.class, () -> packing.packSameParts("", 1));
    assertThrows(IllegalArgumentException.class, () -> packing.packSameParts("LEG", 0));
  }
}