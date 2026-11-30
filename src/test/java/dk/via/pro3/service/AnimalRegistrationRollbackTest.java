package dk.via.pro3.service;

import dk.via.pro3.messaging.OutboxService;
import dk.via.pro3.model.Animal;
import dk.via.pro3.repository.AnimalRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;

@SpringBootTest
@ActiveProfiles("station1")
class AnimalRegistrationRollbackTest {

  @Autowired private AnimalRegistrationService service;
  @Autowired private AnimalRepository animalRepository;
  @MockitoBean private OutboxService outbox;

  @Test
  void animalIsNotSavedWhenItsEventCannotBeStored() {
    animalRepository.deleteAll();
    doThrow(new RuntimeException("outbox unavailable")).when(outbox).enqueue(anyString(), any());

    assertThrows(RuntimeException.class,
        () -> service.registerAnimal(new Animal("RB-1", 300, LocalDate.now(), "Farm")));

    assertTrue(animalRepository.findById("RB-1").isEmpty(), "@Transactional must roll the animal back");
  }
}