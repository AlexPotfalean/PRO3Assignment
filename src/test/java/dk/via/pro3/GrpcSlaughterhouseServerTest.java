package dk.via.pro3;

import dk.via.pro3.messaging.Events;
import dk.via.pro3.pro3assignment.grpc.AnimalListResponse;
import dk.via.pro3.pro3assignment.grpc.AnimalRequest;
import dk.via.pro3.pro3assignment.grpc.ProductListResponse;
import dk.via.pro3.pro3assignment.grpc.ProductRequest;
import dk.via.pro3.repository.PartRecordRepository;
import dk.via.pro3.repository.ProductRecordRepository;
import dk.via.pro3.service.GrpcSlaughterhouseServer;
import dk.via.pro3.service.RecallService;
import io.grpc.stub.StreamObserver;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@ActiveProfiles("recall")
class GrpcSlaughterhouseServerTest {

  @Autowired private GrpcSlaughterhouseServer grpcServer;
  @Autowired private RecallService recallService;
  @Autowired private PartRecordRepository partRepository;
  @Autowired private ProductRecordRepository productRepository;

  @BeforeEach
  void setUp() {
    productRepository.deleteAll();
    partRepository.deleteAll();
    // tray 1 holds parts of A-101 and A-102, tray 2 holds a part of A-103
    recallService.recordPart(new Events.PartRegistered(1, "A-101", "LEG", 20, 1));
    recallService.recordPart(new Events.PartRegistered(2, "A-102", "LEG", 20, 1));
    recallService.recordPart(new Events.PartRegistered(3, "A-103", "LOIN", 10, 2));
    recallService.recordProduct(new Events.ProductCreated(10, "PACK", List.of(1L)));
    recallService.recordProduct(new Events.ProductCreated(11, "HALF_ANIMAL", List.of(1L, 2L)));
  }

  private <T> T call(Consumer<StreamObserver<T>> rpc) {
    AtomicReference<T> result = new AtomicReference<>();
    rpc.accept(new StreamObserver<>() {
      @Override public void onNext(T value) { result.set(value); }
      @Override public void onError(Throwable t) { throw new AssertionError(t); }
      @Override public void onCompleted() { }
    });
    return result.get();
  }

  @Test
  void animalsForProduct() {
    AnimalListResponse pack = call(o -> grpcServer.getAnimalsForProduct(
        ProductRequest.newBuilder().setProductId(10).build(), o));
    assertEquals(Set.of("A-101", "A-102"), Set.copyOf(pack.getRegistrationNumbersList()));

    AnimalListResponse half = call(o -> grpcServer.getAnimalsForProduct(
        ProductRequest.newBuilder().setProductId(11).build(), o));
    assertEquals(Set.of("A-101", "A-102", "A-103"), Set.copyOf(half.getRegistrationNumbersList()));
  }

  @Test
  void productsForAnimal() {
    ProductListResponse a101 = call(o -> grpcServer.getProductsForAnimal(
        AnimalRequest.newBuilder().setRegistrationNumber("A-101").build(), o));
    assertEquals(Set.of(10L, 11L), Set.copyOf(a101.getProductIdsList()));

    ProductListResponse a103 = call(o -> grpcServer.getProductsForAnimal(
        AnimalRequest.newBuilder().setRegistrationNumber("A-103").build(), o));
    assertEquals(List.of(11L), a103.getProductIdsList());
  }

  @Test
  void unknownIdsGiveEmptyAnswers() {
    AnimalListResponse none = call(o -> grpcServer.getAnimalsForProduct(
        ProductRequest.newBuilder().setProductId(999).build(), o));
    assertTrue(none.getRegistrationNumbersList().isEmpty());

    ProductListResponse noProducts = call(o -> grpcServer.getProductsForAnimal(
        AnimalRequest.newBuilder().setRegistrationNumber("NOPE").build(), o));
    assertTrue(noProducts.getProductIdsList().isEmpty());
  }

  @Test
  void redeliveredEventsDoNotDuplicate() {
    recallService.recordPart(new Events.PartRegistered(1, "A-101", "LEG", 20, 1));
    assertEquals(3, partRepository.count());
  }
}