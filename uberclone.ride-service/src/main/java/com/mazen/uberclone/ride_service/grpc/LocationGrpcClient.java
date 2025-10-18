package com.mazen.uberclone.ride_service.grpc;

import com.mazen.uberclone.grpc.*;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.concurrent.TimeUnit;

@Service
@Slf4j
public class LocationGrpcClient {

    @GrpcClient("location-service")
    private LocationGrpcServiceGrpc.LocationGrpcServiceBlockingStub locationServiceStub;

    public Flux<DriverLocationGrpc> getNearbyDrivers(double latitude, double longitude, double radiusKm) {
        log.info("Calling location service via gRPC to find nearby drivers");

        return Mono.fromCallable(() -> {
            NearbyDriversGrpcRequest request = NearbyDriversGrpcRequest.newBuilder()
                    .setLatitude(latitude)
                    .setLongitude(longitude)
                    .setRadiusKm(radiusKm)
                    .build();

            try {
                NearbyDriversGrpcResponse response = locationServiceStub
                        .withDeadlineAfter(5, TimeUnit.SECONDS)
                        .getNearbyDrivers(request);

                log.info("Received {} nearby drivers via gRPC", response.getDriversCount());
                return response.getDriversList();
            } catch (Exception e) {
                log.error("gRPC call failed: {}", e.getMessage());
                throw e;
            }
        }).flatMapMany(Flux::fromIterable);
    }

    public Mono<Boolean> updateDriverLocation(String driverId, double latitude,
                                              double longitude, boolean isAvailable) {
        log.info("Calling location service via gRPC to update driver location");

        return Mono.fromCallable(() -> {
            UpdateLocationGrpcRequest request = UpdateLocationGrpcRequest.newBuilder()
                    .setDriverId(driverId)
                    .setLatitude(latitude)
                    .setLongitude(longitude)
                    .setIsAvailable(isAvailable)
                    .build();

            UpdateLocationGrpcResponse response = locationServiceStub
                    .withDeadlineAfter(5, TimeUnit.SECONDS)
                    .updateDriverLocation(request);

            return response.getSuccess();
        });
    }
}