package dk.via.pro3.controller;

import dk.via.pro3.model.PackablePart;
import dk.via.pro3.model.Product;
import dk.via.pro3.service.PackingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@Profile("station3")
@Tag(name = "Packing", description = "Station 3: products")
public class ProductController {

  /** productType PACK needs partType + quantity; HALF_ANIMAL needs nothing else. */
  public record ProductRequest(String productType, String partType, Integer quantity) {
  }

  private final PackingService service;

  public ProductController(PackingService service) {
    this.service = service;
  }

  @Operation(summary = "Pack a product (PACK of N same parts, or HALF_ANIMAL)")
  @PostMapping("/products")
  public ResponseEntity<Product> createProduct(@RequestBody ProductRequest request) {
    String kind = request.productType() == null ? "" : request.productType().trim().toUpperCase();
    Product product = switch (kind) {
      case "PACK" -> service.packSameParts(request.partType(), request.quantity() == null ? 0 : request.quantity());
      case "HALF_ANIMAL" -> service.packHalfAnimal();
      default -> throw new IllegalArgumentException("productType must be PACK or HALF_ANIMAL");
    };
    return ResponseEntity.status(HttpStatus.CREATED).body(product);
  }

  @Operation(summary = "One product with the trays its parts came from")
  @GetMapping("/products/{id}")
  public ResponseEntity<Product> getProduct(@PathVariable long id) {
    return service.getProduct(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
  }

  @Operation(summary = "Parts of a type that are not packed yet")
  @GetMapping("/parts")
  public List<PackablePart> unpackedParts(@RequestParam String partType) {
    return service.getUnpackedParts(partType);
  }
}