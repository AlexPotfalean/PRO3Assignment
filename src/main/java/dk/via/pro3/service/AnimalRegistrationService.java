package dk.via.pro3.service;

import dk.via.pro3.messaging.Events;
import dk.via.pro3.messaging.Messaging;
import dk.via.pro3.messaging.OutboxService;
import dk.via.pro3.model.Animal;
import dk.via.pro3.repository.AnimalRepository;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@Profile("station1")
public class AnimalRegistrationService {

  private final AnimalRepository animalRepository;
  private final OutboxService outbox;

  public AnimalRegistrationService(AnimalRepository animalRepository, OutboxService outbox) {
    this.animalRepository = animalRepository;
    this.outbox = outbox;
  }

  /** The animal and its "animal.registered" event are saved in one transaction. */
  @Transactional
  public Animal registerAnimal(Animal animal) {
    if (animal.getRegistrationNumber() == null || animal.getRegistrationNumber().isBlank()) {
      throw new IllegalArgumentException("registrationNumber is required");
    }
    if (animal.getWeight() <= 0) {
      throw new IllegalArgumentException("weight must be positive");
    }
    if (animal.getOrigin() == null || animal.getOrigin().isBlank()) {
      throw new IllegalArgumentException("origin is required");
    }
    if (animal.getDate() == null) {
      animal.setDate(LocalDate.now());
    }
    if (animalRepository.existsById(animal.getRegistrationNumber())) {
      throw new IllegalStateException("Animal " + animal.getRegistrationNumber() + " is already registered");
    }
    Animal saved = animalRepository.save(animal);
    outbox.enqueue(Messaging.ANIMAL_REGISTERED, new Events.AnimalRegistered(
        saved.getRegistrationNumber(), saved.getWeight(), saved.getDate(), saved.getOrigin()));
    return saved;
  }

  public Optional<Animal> getAnimalByRegistrationNumber(String registrationNumber) {
    return animalRepository.findById(registrationNumber);
  }

  public List<Animal> getAnimalsByDate(LocalDate date) {
    return animalRepository.findByDate(date);
  }

  public List<Animal> getAnimalsByOrigin(String origin) {
    return animalRepository.findByOrigin(origin);
  }

  public List<Animal> getAllAnimals() {
    return animalRepository.findAll();
  }
}