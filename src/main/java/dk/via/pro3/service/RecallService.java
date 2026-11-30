package dk.via.pro3.service;

import dk.via.pro3.messaging.Events;
import dk.via.pro3.model.PartRecord;
import dk.via.pro3.model.ProductRecord;
import dk.via.pro3.repository.PartRecordRepository;
import dk.via.pro3.repository.ProductRecordRepository;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;

/**
 * Traceability is tray-based: a product belongs to an animal when it contains a tray that
 * holds a part of that animal. That is conservative, which is what a recall needs.
 */
@Service
@Profile("recall")
public class RecallService {

  private final PartRecordRepository partRepository;
  private final ProductRecordRepository productRepository;

  public RecallService(PartRecordRepository partRepository, ProductRecordRepository productRepository) {
    this.partRepository = partRepository;
    this.productRepository = productRepository;
  }

  @Transactional
  public void recordPart(Events.PartRegistered event) {
    partRepository.save(new PartRecord(event.partId(), event.animalRegistrationNumber(), event.trayId()));
  }

  @Transactional
  public void recordProduct(Events.ProductCreated event) {
    productRepository.save(new ProductRecord(event.productId(), event.productType(),
        new HashSet<>(event.trayIds())));
  }

  public List<String> getAnimalsForProduct(long productId) {
    return productRepository.findById(productId)
        .filter(product -> !product.getTrayIds().isEmpty())
        .map(product -> partRepository.findAnimalsInTrays(product.getTrayIds()))
        .orElse(List.of());
  }

  public List<Long> getProductsForAnimal(String registrationNumber) {
    List<Long> trayIds = partRepository.findTrayIdsByAnimal(registrationNumber);
    if (trayIds.isEmpty()) {
      return List.of();
    }
    return productRepository.findProductIdsByTrays(trayIds);
  }
}