package dk.via.pro3.service;

import dk.via.pro3.messaging.Events;
import dk.via.pro3.messaging.Messaging;
import dk.via.pro3.messaging.OutboxService;
import dk.via.pro3.model.Animal;
import dk.via.pro3.model.AnimalPart;
import dk.via.pro3.model.Tray;
import dk.via.pro3.repository.AnimalPartRepository;
import dk.via.pro3.repository.AnimalRepository;
import dk.via.pro3.repository.TrayRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Profile("station2")
public class CuttingService {

  private final AnimalRepository animalRepository;
  private final AnimalPartRepository partRepository;
  private final TrayRepository trayRepository;
  private final OutboxService outbox;
  private final double trayCapacity;

  public CuttingService(AnimalRepository animalRepository, AnimalPartRepository partRepository,
      TrayRepository trayRepository, OutboxService outbox,
      @Value("${station2.tray-capacity-kg:50.0}") double trayCapacity) {
    this.animalRepository = animalRepository;
    this.partRepository = partRepository;
    this.trayRepository = trayRepository;
    this.outbox = outbox;
    this.trayCapacity = trayCapacity;
  }

  /** Subscriber side: remember animals that arrived at station 1 (idempotent). */
  @Transactional
  public void registerKnownAnimal(Events.AnimalRegistered event) {
    if (!animalRepository.existsById(event.registrationNumber())) {
      animalRepository.save(new Animal(
          event.registrationNumber(), event.weight(), event.date(), event.origin()));
    }
  }

  /** Weighs a part, puts it in a tray of the same type with room left (or a new tray) and publishes it. */
  @Transactional
  public AnimalPart registerPart(String animalRegistrationNumber, String partType, double weight) {
    if (partType == null || partType.isBlank()) {
      throw new IllegalArgumentException("partType is required");
    }
    if (weight <= 0) {
      throw new IllegalArgumentException("weight must be positive");
    }
    if (weight > trayCapacity) {
      throw new IllegalArgumentException("A part cannot weigh more than a tray holds (" + trayCapacity + " kg)");
    }
    Animal animal = animalRepository.findById(animalRegistrationNumber).orElseThrow(() ->
        new IllegalStateException("Animal " + animalRegistrationNumber + " has not arrived at station 2 yet"));

    String type = partType.trim().toUpperCase();
    Tray tray = trayRepository.findTraysWithRoom(type, weight).stream().findFirst()
        .orElseGet(() -> trayRepository.save(new Tray(null, type, trayCapacity)));
    tray.setCurrentWeight(tray.getCurrentWeight() + weight);
    trayRepository.save(tray);

    AnimalPart part = partRepository.save(new AnimalPart(type, weight, animal, tray));
    outbox.enqueue(Messaging.PART_REGISTERED, new Events.PartRegistered(
        part.getId(), animalRegistrationNumber, type, weight, tray.getId()));
    return part;
  }

  public List<AnimalPart> getPartsByAnimal(String registrationNumber) {
    return partRepository.findByAnimal_RegistrationNumber(registrationNumber);
  }

  public List<Tray> getTrays() {
    return trayRepository.findAll();
  }

  public Optional<Tray> getTray(long id) {
    return trayRepository.findById(id);
  }

  public List<AnimalPart> getPartsInTray(long trayId) {
    return partRepository.findByTray_Id(trayId);
  }
}