package dk.via.pro3.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "recall_parts")
public class PartRecord {

  @Id
  private Long id;

  @Column(name = "animal_registration_number")
  private String animalRegistrationNumber;

  @Column(name = "tray_id")
  private Long trayId;

  public PartRecord() {
  }

  public PartRecord(Long id, String animalRegistrationNumber, Long trayId) {
    this.id = id;
    this.animalRegistrationNumber = animalRegistrationNumber;
    this.trayId = trayId;
  }

  public Long getId() { return id; }
  public String getAnimalRegistrationNumber() { return animalRegistrationNumber; }
  public Long getTrayId() { return trayId; }
}