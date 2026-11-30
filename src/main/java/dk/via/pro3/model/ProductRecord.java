package dk.via.pro3.model;

import jakarta.persistence.*;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "recall_products")
public class ProductRecord {

  @Id
  private Long id;

  @Column(name = "product_type")
  private String productType;

  @ElementCollection(fetch = FetchType.EAGER)
  @CollectionTable(name = "recall_product_trays", joinColumns = @JoinColumn(name = "product_id"))
  @Column(name = "tray_id")
  private Set<Long> trayIds = new HashSet<>();

  public ProductRecord() {
  }

  public ProductRecord(Long id, String productType, Set<Long> trayIds) {
    this.id = id;
    this.productType = productType;
    this.trayIds = new HashSet<>(trayIds);
  }

  public Long getId() { return id; }
  public String getProductType() { return productType; }
  public Set<Long> getTrayIds() { return trayIds; }
}