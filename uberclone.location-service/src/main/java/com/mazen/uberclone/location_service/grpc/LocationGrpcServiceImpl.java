package com.mazen.uberclone.location_service.grpc;

import com.mazen.uberclone.grpc.*;
import com.mazen.uberclone.location_service.dto.DriverLocation;
import com.mazen.uberclone.location_service.dto.NearbyDriversRequest;
import com.mazen.uberclone.location_service.service.LocationService;
import io.grpc.stub.StreamObserver;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.server.service.GrpcService;

@GrpcService
@RequiredArgsConstructor
@Slf4j
public class LocationGrpcServiceImpl extends LocationGrpcServiceGrpc.LocationGrpcServiceImplBase {

    private final LocationService locationService;

    @Override
    public void getNearbyDrivers(NearbyDriversGrpcRequest request,
                                 StreamObserver<NearbyDriversGrpcResponse> responseObserver) {

        log.info("gRPC request received for nearby drivers at: {}, {}",
                request.getLatitude(), request.getLongitude());

        NearbyDriversRequest serviceRequest = new NearbyDriversRequest();
        serviceRequest.setLatitude(request.getLatitude());
        serviceRequest.setLongitude(request.getLongitude());
        serviceRequest.setRadiusKm(request.getRadiusKm());

        locationService.findNearbyAvailableDrivers(serviceRequest)
                .map(this::mapToGrpcDriver)
                .collectList()
                .map(drivers -> NearbyDriversGrpcResponse.newBuilder()
                        .addAllDrivers(drivers)
                        .build())
                .defaultIfEmpty(NearbyDriversGrpcResponse.getDefaultInstance())
                .subscribe(
                        response -> {
                            responseObserver.onNext(response);
                            responseObserver.onCompleted();
                            log.info("gRPC response sent with {} drivers", response.getDriversCount());
                        },
                        error -> {
                            log.error("Error finding nearby drivers via gRPC: {}", error.getMessage());
                            responseObserver.onError(error);
                        }
                );
    }

    @Override
    public void updateDriverLocation(UpdateLocationGrpcRequest request,
                                     StreamObserver<UpdateLocationGrpcResponse> responseObserver) {

        log.info("gRPC request to update driver {} location", request.getDriverId());

        locationService.updateDriverLocation(
                request.getDriverId(),
                request.getLatitude(),
                request.getLongitude(),
                request.getIsAvailable()
        ).subscribe(
                result -> {
                    UpdateLocationGrpcResponse response = UpdateLocationGrpcResponse.newBuilder()
                            .setSuccess(true)
                            .setMessage("Location updated successfully")
                            .build();
                    responseObserver.onNext(response);
                    responseObserver.onCompleted();
                },
                error -> {
                    log.error("Error updating location via gRPC: {}", error.getMessage());
                    responseObserver.onError(error);
                }
        );
    }

    private DriverLocationGrpc mapToGrpcDriver(DriverLocation driver) {
        return DriverLocationGrpc.newBuilder()
                .setDriverId(driver.getDriverId())
                .setLatitude(driver.getLatitude())
                .setLongitude(driver.getLongitude())
                .setIsAvailable(driver.getIsAvailable())
                .build();
    }
}