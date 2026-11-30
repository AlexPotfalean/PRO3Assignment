package dk.via.pro3.model;

import jakarta.persistence.*;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "products")
public class Product {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "product_type")
  private String productType;

  /** References back to the trays the parts came from. */
  @ElementCollection(fetch = FetchType.EAGER)
  @CollectionTable(name = "product_trays", joinColumns = @JoinColumn(name = "product_id"))
  @Column(name = "tray_id")
  private Set<Long> trayIds = new HashSet<>();

  public Product() {
  }

  public Long getId() { return id; }
  public void setId(Long id) { this.id = id; }
  public String getProductType() { return productType; }
  public void setProductType(String productType) { this.productType = productType; }
  public Set<Long> getTrayIds() { return trayIds; }
  public void setTrayIds(Set<Long> trayIds) { this.trayIds = trayIds; }
}