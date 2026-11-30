package dk.via.pro3.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "animal_parts")
public class AnimalPart {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "part_type")
  private String partType;

  @Column(name = "weight")
  private double weight;

  @ManyToOne
  @JoinColumn(name = "animal_registration_number")
  private Animal animal;

  @ManyToOne
  @JoinColumn(name = "tray_id")
  private Tray tray;

  public AnimalPart() {
  }

  public AnimalPart(String partType, double weight, Animal animal, Tray tray) {
    this.partType = partType;
    this.weight = weight;
    this.animal = animal;
    this.tray = tray;
  }

  public AnimalPart(Long id, String partType, double weight, Animal animal, Tray tray) {
    this.id = id;
    this.partType = partType;
    this.weight = weight;
    this.animal = animal;
    this.tray = tray;
  }

  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public String getPartType() {
    return partType;
  }

  public void setPartType(String partType) {
    this.partType = partType;
  }

  public double getWeight() {
    return weight;
  }

  public void setWeight(double weight) {
    this.weight = weight;
  }

  public Animal getAnimal() {
    return animal;
  }

  public void setAnimal(Animal animal) {
    this.animal = animal;
  }

  public String getAnimalRegistrationNumber() {
    return animal != null ? animal.getRegistrationNumber() : null;
  }

  public Tray getTray() {
    return tray;
  }

  public void setTray(Tray tray) {
    this.tray = tray;
  }

  public Long getTrayId() {
    return tray != null ? tray.getId() : null;
  }
}