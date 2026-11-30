package dk.via.pro3.controller;

import dk.via.pro3.service.RecallService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
@Profile("recall")
@Tag(name = "Recall", description = "Traceability, also available via gRPC")
public class RecallController {

  private final RecallService service;

  public RecallController(RecallService service) {
    this.service = service;
  }

  @Operation(summary = "Ids of all products that might contain parts of this animal")
  @GetMapping("/animals/{registrationNumber}/products")
  public List<Long> productsOfAnimal(@PathVariable String registrationNumber) {
    return service.getProductsForAnimal(registrationNumber);
  }

  @Operation(summary = "Registration numbers of all animals involved in this product")
  @GetMapping("/products/{productId}/animals")
  public List<String> animalsOfProduct(@PathVariable long productId) {
    return service.getAnimalsForProduct(productId);
  }
}