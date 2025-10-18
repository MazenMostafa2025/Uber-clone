package com.mazen.uberclone.ride_service.grpc;

import com.mazen.uberclone.dto.Location;
import com.mazen.uberclone.event.NotificationEvent;
import com.mazen.uberclone.grpc.DriverLocationGrpc;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
@Slf4j
public class RideMatchingService {

    private final LocationGrpcClient locationGrpcClient;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    /**
     * Find nearby drivers and notify them about the ride request
     * This uses gRPC to communicate with Location Service
     */
    public Flux<String> notifyNearbyDrivers(String rideId, Location pickupLocation,
                                            Double estimatedFare, Double radiusKm) {

        log.info("Finding nearby drivers for ride {} using gRPC", rideId);

        return locationGrpcClient.getNearbyDrivers(
                        pickupLocation.getLatitude(),
                        pickupLocation.getLongitude(),
                        radiusKm != null ? radiusKm : 5.0
                )
                .filter(DriverLocationGrpc::getIsAvailable)
                .flatMap(driver -> {
                    // Send notification to driver via Kafka
                    NotificationEvent notification = new NotificationEvent(
                            driver.getDriverId(),
                            null, // Phone number will be fetched by notification service
                            String.format("New ride request! Pickup: %s, Estimated Fare: $%.2f",
                                    pickupLocation.getAddress(), estimatedFare),
                            NotificationEvent.NotificationType.RIDE_REQUEST
                    );

                    return Mono.fromRunnable(() ->
                            kafkaTemplate.send("ride-notifications", driver.getDriverId(), notification)
                    ).thenReturn(driver.getDriverId());
                })
                .doOnComplete(() -> log.info("Notified nearby drivers for ride {}", rideId));
    }
}