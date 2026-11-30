package dk.via.pro3.repository;

import dk.via.pro3.model.ProductRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

public interface ProductRecordRepository extends JpaRepository<ProductRecord, Long> {

  @Query("select distinct pr.id from ProductRecord pr join pr.trayIds t "
      + "where t in :trayIds order by pr.id")
  List<Long> findProductIdsByTrays(@Param("trayIds") Collection<Long> trayIds);
}