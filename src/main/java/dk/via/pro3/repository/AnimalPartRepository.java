package dk.via.pro3.repository;

import dk.via.pro3.model.AnimalPart;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AnimalPartRepository extends JpaRepository<AnimalPart, Long> {
  List<AnimalPart> findByTray_Id(Long trayId);
  List<AnimalPart> findByAnimal_RegistrationNumber(String animalRegistrationNumber);
}