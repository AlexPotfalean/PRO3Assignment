package dk.via.pro3.controller;

import dk.via.pro3.model.Animal;
import dk.via.pro3.service.AnimalRegistrationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.context.annotation.Profile;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/animals")
@Profile("station1")
@Tag(name = "Animal registration", description = "Station 1: animals arriving at the slaughterhouse")
public class AnimalController {

  private final AnimalRegistrationService service;

  public AnimalController(AnimalRegistrationService service) {
    this.service = service;
  }

  @Operation(summary = "Register an arriving animal")
  @ApiResponses({
      @ApiResponse(responseCode = "201", description = "Registered"),
      @ApiResponse(responseCode = "400", description = "Invalid data"),
      @ApiResponse(responseCode = "409", description = "Registration number already used")})
  @PostMapping
  public ResponseEntity<Animal> registerAnimal(@RequestBody Animal animal) {
    return ResponseEntity.status(HttpStatus.CREATED).body(service.registerAnimal(animal));
  }

  @Operation(summary = "Get the details of one animal")
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Found"),
      @ApiResponse(responseCode = "404", description = "Unknown registration number")})
  @GetMapping("/{registrationNumber}")
  public ResponseEntity<Animal> getAnimal(@PathVariable String registrationNumber) {
    return service.getAnimalByRegistrationNumber(registrationNumber)
        .map(ResponseEntity::ok)
        .orElse(ResponseEntity.notFound().build());
  }

  @Operation(summary = "List animals, optionally by arrival date (yyyy-MM-dd) or by origin (farm)")
  @GetMapping
  public ResponseEntity<List<Animal>> getAnimals(
      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
      @RequestParam(required = false) String origin) {
    if (date != null) {
      return ResponseEntity.ok(service.getAnimalsByDate(date));
    }
    if (origin != null) {
      return ResponseEntity.ok(service.getAnimalsByOrigin(origin));
    }
    return ResponseEntity.ok(service.getAllAnimals());
  }
}