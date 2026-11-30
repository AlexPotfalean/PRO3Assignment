package dk.via.pro3.controller;

import dk.via.pro3.model.Animal;
import dk.via.pro3.service.AnimalRegistrationService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AnimalController.class)
@ActiveProfiles("station1")
class AnimalControllerTest {

  @Autowired private MockMvc mockMvc;
  @Autowired private ObjectMapper objectMapper;
  @MockitoBean private AnimalRegistrationService service;

  private final LocalDate arrival = LocalDate.of(2026, 11, 15);

  @Test
  void registerAnimal_returnsCreatedAnimal() throws Exception {
    Animal input = new Animal("DK-1001", 420.5, arrival, "GreenValleyFarm");
    when(service.registerAnimal(any(Animal.class))).thenReturn(input);

    mockMvc.perform(post("/api/animals")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(input)))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.registrationNumber").value("DK-1001"))
        .andExpect(jsonPath("$.weight").value(420.5))
        .andExpect(jsonPath("$.date").value("2026-11-15"))
        .andExpect(jsonPath("$.origin").value("GreenValleyFarm"));
    verify(service).registerAnimal(any(Animal.class));
  }

  @Test
  void registerAnimal_invalid_returnsBadRequest() throws Exception {
    when(service.registerAnimal(any(Animal.class)))
        .thenThrow(new IllegalArgumentException("weight must be positive"));

    mockMvc.perform(post("/api/animals")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(new Animal("DK-1", -1, arrival, "Farm"))))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.error").value("weight must be positive"));
  }

  @Test
  void registerAnimal_duplicate_returnsConflict() throws Exception {
    when(service.registerAnimal(any(Animal.class)))
        .thenThrow(new IllegalStateException("Animal DK-1 is already registered"));

    mockMvc.perform(post("/api/animals")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(new Animal("DK-1", 300, arrival, "Farm"))))
        .andExpect(status().isConflict());
  }

  @Test
  void getAnimal_whenFound_returnsOk() throws Exception {
    when(service.getAnimalByRegistrationNumber("DK-1001"))
        .thenReturn(Optional.of(new Animal("DK-1001", 420.5, arrival, "GreenValleyFarm")));

    mockMvc.perform(get("/api/animals/DK-1001"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.registrationNumber").value("DK-1001"))
        .andExpect(jsonPath("$.origin").value("GreenValleyFarm"));
  }

  @Test
  void getAnimal_whenMissing_returnsNotFound() throws Exception {
    when(service.getAnimalByRegistrationNumber("UNKNOWN")).thenReturn(Optional.empty());
    mockMvc.perform(get("/api/animals/UNKNOWN")).andExpect(status().isNotFound());
  }

  @Test
  void getAnimalsByDate_returnsMatchingAnimals() throws Exception {
    when(service.getAnimalsByDate(arrival))
        .thenReturn(List.of(new Animal("DK-1001", 420.5, arrival, "GreenValleyFarm")));

    mockMvc.perform(get("/api/animals").param("date", "2026-11-15"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[0].registrationNumber").value("DK-1001"))
        .andExpect(jsonPath("$[0].date").value("2026-11-15"));
  }

  @Test
  void getAnimalsByOrigin_returnsMatchingAnimals() throws Exception {
    when(service.getAnimalsByOrigin("GreenValleyFarm"))
        .thenReturn(List.of(new Animal("DK-1001", 420.5, arrival, "GreenValleyFarm")));

    mockMvc.perform(get("/api/animals").param("origin", "GreenValleyFarm"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[0].origin").value("GreenValleyFarm"));
  }
}