package dk.via.pro3.messaging;

import java.time.LocalDate;
import java.util.List;

public final class Events {

  private Events() {
  }

  public record AnimalRegistered(String registrationNumber, double weight, LocalDate date, String origin) {
  }

  public record PartRegistered(long partId, String animalRegistrationNumber, String partType,
                               double weight, long trayId) {
  }

  public record ProductCreated(long productId, String productType, List<Long> trayIds) {
  }
}