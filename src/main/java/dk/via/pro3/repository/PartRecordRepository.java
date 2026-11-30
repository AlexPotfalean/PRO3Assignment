package dk.via.pro3.repository;

import dk.via.pro3.model.PartRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

public interface PartRecordRepository extends JpaRepository<PartRecord, Long> {

  @Query("select distinct p.animalRegistrationNumber from PartRecord p "
      + "where p.trayId in :trayIds order by p.animalRegistrationNumber")
  List<String> findAnimalsInTrays(@Param("trayIds") Collection<Long> trayIds);

  @Query("select distinct p.trayId from PartRecord p where p.animalRegistrationNumber = :reg")
  List<Long> findTrayIdsByAnimal(@Param("reg") String registrationNumber);
}