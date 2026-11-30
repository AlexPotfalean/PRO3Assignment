package dk.via.pro3.service;

import dk.via.pro3.messaging.Events;
import dk.via.pro3.messaging.Messaging;
import dk.via.pro3.messaging.OutboxService;
import dk.via.pro3.model.PackablePart;
import dk.via.pro3.model.Product;
import dk.via.pro3.repository.PackablePartRepository;
import dk.via.pro3.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@Profile("station3")
public class PackingService {

  private final PackablePartRepository partRepository;
  private final ProductRepository productRepository;
  private final OutboxService outbox;
  private final List<String> halfAnimalRecipe;

  public PackingService(PackablePartRepository partRepository, ProductRepository productRepository,
      OutboxService outbox,
      @Value("${station3.half-animal-parts:LEG,LEG,SHOULDER,LOIN,BELLY}") List<String> halfAnimalRecipe) {
    this.partRepository = partRepository;
    this.productRepository = productRepository;
    this.outbox = outbox;
    this.halfAnimalRecipe = halfAnimalRecipe;
  }

  /** Subscriber side: a part has been cut at station 2 (idempotent). */
  @Transactional
  public void ingestPart(Events.PartRegistered event) {
    if (!partRepository.existsById(event.partId())) {
      partRepository.save(new PackablePart(event.partId(), event.partType(), event.weight(),
          event.trayId(), event.animalRegistrationNumber()));
    }
  }

  /** A package with N parts of the same kind (for repackaging in supermarkets). */
  @Transactional
  public Product packSameParts(String partType, int quantity) {
    if (partType == null || partType.isBlank()) {
      throw new IllegalArgumentException("partType is required");
    }
    if (quantity <= 0) {
      throw new IllegalArgumentException("quantity must be positive");
    }
    String type = partType.trim().toUpperCase();
    List<PackablePart> available = partRepository.findByPartTypeAndProductIdIsNullOrderByIdAsc(type);
    if (available.size() < quantity) {
      throw new IllegalStateException("Only " + available.size() + " unpacked " + type + " part(s) available");
    }
    return createProduct("PACK", new ArrayList<>(available.subList(0, quantity)));
  }

  /** "Half an animal": all expected parts, not necessarily from the same animal. */
  @Transactional
  public Product packHalfAnimal() {
    Map<String, Integer> needed = new LinkedHashMap<>();
    for (String type : halfAnimalRecipe) {
      needed.merge(type.trim().toUpperCase(), 1, Integer::sum);
    }
    List<PackablePart> selected = new ArrayList<>();
    for (Map.Entry<String, Integer> entry : needed.entrySet()) {
      List<PackablePart> available =
          partRepository.findByPartTypeAndProductIdIsNullOrderByIdAsc(entry.getKey());
      if (available.size() < entry.getValue()) {
        throw new IllegalStateException("Half animal needs " + entry.getValue() + " x " + entry.getKey()
            + " but only " + available.size() + " available");
      }
      selected.addAll(available.subList(0, entry.getValue()));
    }
    return createProduct("HALF_ANIMAL", selected);
  }

  public Optional<Product> getProduct(long id) {
    return productRepository.findById(id);
  }

  public List<PackablePart> getUnpackedParts(String partType) {
    return partRepository.findByPartTypeAndProductIdIsNullOrderByIdAsc(partType.trim().toUpperCase());
  }

  private Product createProduct(String productType, List<PackablePart> parts) {
    Product product = new Product();
    product.setProductType(productType);
    for (PackablePart part : parts) {
      product.getTrayIds().add(part.getTrayId());
    }
    Product saved = productRepository.save(product);
    for (PackablePart part : parts) {
      part.setProductId(saved.getId());
    }
    partRepository.saveAll(parts);
    outbox.enqueue(Messaging.PRODUCT_CREATED,
        new Events.ProductCreated(saved.getId(), productType, List.copyOf(saved.getTrayIds())));
    return saved;
  }
}