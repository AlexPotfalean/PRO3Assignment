package dk.via.pro3.repository;

import dk.via.pro3.model.Tray;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface TrayRepository extends JpaRepository<Tray, Long> {

  @Query("select t from Tray t where t.partType = :partType "
      + "and t.currentWeight + :weight <= t.maxWeightCapacity order by t.id")
  List<Tray> findTraysWithRoom(@Param("partType") String partType, @Param("weight") double weight);
}