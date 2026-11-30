package dk.via.pro3.service;

import dk.via.pro3.pro3assignment.grpc.AnimalListResponse;
import dk.via.pro3.pro3assignment.grpc.AnimalRequest;
import dk.via.pro3.pro3assignment.grpc.ProductListResponse;
import dk.via.pro3.pro3assignment.grpc.ProductRequest;
import dk.via.pro3.pro3assignment.grpc.SlaughterhouseQueryServiceGrpc;
import io.grpc.stub.StreamObserver;
import org.springframework.context.annotation.Profile;
import org.springframework.grpc.server.service.GrpcService;

@GrpcService
@Profile("recall")
public class GrpcSlaughterhouseServer extends SlaughterhouseQueryServiceGrpc.SlaughterhouseQueryServiceImplBase {

  private final RecallService recallService;

  public GrpcSlaughterhouseServer(RecallService recallService) {
    this.recallService = recallService;
  }

  @Override
  public void getAnimalsForProduct(ProductRequest request, StreamObserver<AnimalListResponse> responseObserver) {
    responseObserver.onNext(AnimalListResponse.newBuilder()
        .addAllRegistrationNumbers(recallService.getAnimalsForProduct(request.getProductId()))
        .build());
    responseObserver.onCompleted();
  }

  @Override
  public void getProductsForAnimal(AnimalRequest request, StreamObserver<ProductListResponse> responseObserver) {
    responseObserver.onNext(ProductListResponse.newBuilder()
        .addAllProductIds(recallService.getProductsForAnimal(request.getRegistrationNumber()))
        .build());
    responseObserver.onCompleted();
  }
}