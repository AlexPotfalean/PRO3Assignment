package dk.via.pro3.messaging;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OutboxRepository extends JpaRepository<OutboxMessage, Long> {
  List<OutboxMessage> findTop50BySentFalseOrderByIdAsc();
}