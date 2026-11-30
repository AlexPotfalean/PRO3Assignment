package dk.via.pro3.messaging;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

/** Stores an event in the same transaction as the business data (all or nothing). */
@Service
public class OutboxService {

  private final OutboxRepository repository;
  private final ObjectMapper mapper;

  public OutboxService(OutboxRepository repository, ObjectMapper mapper) {
    this.repository = repository;
    this.mapper = mapper;
  }

  @Transactional
  public void enqueue(String routingKey, Object event) {
    repository.save(new OutboxMessage(routingKey, mapper.writeValueAsString(event)));
  }
}