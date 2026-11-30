package dk.via.pro3.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "animals")
public class Animal {

  @Id
  @Column(name = "registration_number")
  private String registrationNumber;

  private double weight;

  private LocalDate date;

  private String origin;

  @OneToMany(mappedBy = "animal", cascade = CascadeType.ALL)
  private List<AnimalPart> parts = new ArrayList<>();

  public Animal() {
  }

  public Animal(String registrationNumber, double weight, LocalDate date, String origin) {
    this.registrationNumber = registrationNumber;
    this.weight = weight;
    this.date = date;
    this.origin = origin;
  }

  public String getRegistrationNumber() {
    return registrationNumber;
  }

  public void setRegistrationNumber(String registrationNumber) {
    this.registrationNumber = registrationNumber;
  }

  public double getWeight() {
    return weight;
  }

  public void setWeight(double weight) {
    this.weight = weight;
  }

  public LocalDate getDate() {
    return date;
  }

  public void setDate(LocalDate date) {
    this.date = date;
  }

  public String getOrigin() {
    return origin;
  }

  public void setOrigin(String origin) {
    this.origin = origin;
  }

  public List<AnimalPart> getParts() {
    return parts;
  }

  public void setParts(List<AnimalPart> parts) {
    this.parts = parts;
  }
}