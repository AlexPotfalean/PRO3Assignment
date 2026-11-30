package dk.via.pro3.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "packable_parts")
public class PackablePart {

  @Id
  private Long id;

  @Column(name = "part_type")
  private String partType;

  private double weight;

  @Column(name = "tray_id")
  private Long trayId;

  @Column(name = "animal_registration_number")
  private String animalRegistrationNumber;

  /** null until the part has been packed into a product. */
  @Column(name = "product_id")
  private Long productId;

  public PackablePart() {
  }

  public PackablePart(Long id, String partType, double weight, Long trayId, String animalRegistrationNumber) {
    this.id = id;
    this.partType = partType;
    this.weight = weight;
    this.trayId = trayId;
    this.animalRegistrationNumber = animalRegistrationNumber;
  }

  public Long getId() { return id; }
  public String getPartType() { return partType; }
  public double getWeight() { return weight; }
  public Long getTrayId() { return trayId; }
  public String getAnimalRegistrationNumber() { return animalRegistrationNumber; }
  public Long getProductId() { return productId; }
  public void setProductId(Long productId) { this.productId = productId; }
}