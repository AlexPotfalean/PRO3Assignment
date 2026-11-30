package dk.via.pro3.controller;

import dk.via.pro3.model.AnimalPart;
import dk.via.pro3.model.Tray;
import dk.via.pro3.service.CuttingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@Profile("station2")
@Tag(name = "Cutting", description = "Station 2: parts and trays")
public class PartController {

  public record PartRequest(String partType, double weight) {
  }

  public record PartView(Long id, String animalRegistrationNumber, String partType, double weight, Long trayId) {
    static PartView from(AnimalPart p) {
      return new PartView(p.getId(), p.getAnimalRegistrationNumber(), p.getPartType(), p.getWeight(), p.getTrayId());
    }
  }

  private final CuttingService service;

  public PartController(CuttingService service) {
    this.service = service;
  }

  @Operation(summary = "Register a part cut from an animal (it is put into a tray automatically)")
  @PostMapping("/animals/{registrationNumber}/parts")
  public ResponseEntity<PartView> registerPart(@PathVariable String registrationNumber,
      @RequestBody PartRequest request) {
    AnimalPart part = service.registerPart(registrationNumber, request.partType(), request.weight());
    return ResponseEntity.status(HttpStatus.CREATED).body(PartView.from(part));
  }

  @Operation(summary = "All parts that came from one animal")
  @GetMapping("/animals/{registrationNumber}/parts")
  public List<PartView> partsOfAnimal(@PathVariable String registrationNumber) {
    return service.getPartsByAnimal(registrationNumber).stream().map(PartView::from).toList();
  }

  @Operation(summary = "All trays with their current weight")
  @GetMapping("/trays")
  public List<Tray> trays() {
    return service.getTrays();
  }

  @Operation(summary = "One tray")
  @GetMapping("/trays/{id}")
  public ResponseEntity<Tray> tray(@PathVariable long id) {
    return service.getTray(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
  }

  @Operation(summary = "The parts in one tray")
  @GetMapping("/trays/{id}/parts")
  public List<PartView> partsInTray(@PathVariable long id) {
    return service.getPartsInTray(id).stream().map(PartView::from).toList();
  }
}