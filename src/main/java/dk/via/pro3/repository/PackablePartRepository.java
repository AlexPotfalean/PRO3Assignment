package dk.via.pro3.repository;

import dk.via.pro3.model.PackablePart;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PackablePartRepository extends JpaRepository<PackablePart, Long> {
  List<PackablePart> findByPartTypeAndProductIdIsNullOrderByIdAsc(String partType);
}