package com.mazen.uberclone.notification_service.consumer;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mazen.uberclone.event.NotificationEvent;
import com.mazen.uberclone.event.RideAcceptedEvent;
import com.mazen.uberclone.event.RideCompletedEvent;
import com.mazen.uberclone.event.RideRequestedEvent;
import com.mazen.uberclone.notification_service.dto.RideNotificationDto;
import com.mazen.uberclone.notification_service.service.SseNotificationService;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
@Slf4j
public class RideEventConsumer {

    private final SseNotificationService sseNotificationService;
    private final ObjectMapper objectMapper;
    private final WebClient.Builder webClientBuilder;
    @KafkaListener(topics = "ride-requested", groupId = "notification-service")
    public void handleRideRequested(ConsumerRecord<String, String> record) {
        try {
            RideRequestedEvent event = objectMapper.readValue(
                    record.value(), RideRequestedEvent.class
            );
            log.info("Processing ride-requested event for ride: {}", event.getRideId());

            // Fetch nearby drivers from Location Service
            fetchNearbyDrivers(
                    event.getPickupLocation().getLatitude(),
                    event.getPickupLocation().getLongitude(),
                    5.0 // 5km radius
            ).subscribe(
                    driverIds -> {
                        if (driverIds.isEmpty()) {
                            log.warn("No nearby drivers found for ride {}", event.getRideId());
                            return;
                        }

                        log.info("Found {} nearby drivers for ride {}", driverIds.size(), event.getRideId());

                        // Create notification DTO
                        RideNotificationDto notification = RideNotificationDto.builder()
                                .rideId(event.getRideId())
                                .riderId(event.getUserId())
                                .type("RIDE_REQUEST")
                                .message(String.format("🚗 New ride request! Estimated fare: $%.2f", event.getEstimatedFare()))
                                .pickupLatitude(event.getPickupLocation().getLatitude())
                                .pickupLongitude(event.getPickupLocation().getLongitude())
                                .pickupAddress(event.getPickupLocation().getAddress())
                                .dropLatitude(event.getDropLocation().getLatitude())
                                .dropLongitude(event.getDropLocation().getLongitude())
                                .dropAddress(event.getDropLocation().getAddress())
                                .estimatedFare(event.getEstimatedFare())
                                .distanceKm(event.getDistanceKm())
                                .timestamp(System.currentTimeMillis())
                                .build();

                        // Send SSE notification to all nearby drivers
                        sseNotificationService.sendNotificationToMultipleUsers(driverIds, notification);
                        log.info("✅ Sent ride request notifications to {} drivers via SSE", driverIds.size());
                    },
                    error -> log.error("Error fetching nearby drivers: {}", error.getMessage())
            );
        } catch (Exception e) {
            log.error("Error processing ride requested event: {}", e.getMessage());
        }
    }

    @KafkaListener(topics = "ride-accepted", groupId = "notification-service")
    public void handleRideAccepted(ConsumerRecord<String, String> record) {
        try {
            log.info("Received ride-accepted event from Kafka");

            RideAcceptedEvent event = objectMapper.readValue(
                    record.value(), RideAcceptedEvent.class
            );

            log.info("Processing ride-accepted event for ride: {}", event.getRideId());

            // Fetch ride details to get rider ID
            fetchRideDetails(event.getRideId()).subscribe(
                    ride -> {
                        // Create notification for rider
                        RideNotificationDto notification = RideNotificationDto.builder()
                                .rideId(event.getRideId())
                                .driverId(event.getDriverId())
                                .type("RIDE_ACCEPTED")
                                .message("✅ Great news! A driver has accepted your ride request.")
                                .timestamp(System.currentTimeMillis())
                                .build();

                        // Send SSE notification to rider
                        sseNotificationService.sendNotificationToUser(ride.getRiderId(), notification);

                        log.info("✅ Sent ride-accepted notification to rider: {} via SSE", ride.getRiderId());
                    },
                    error -> log.error("❌ Error fetching ride details: {}", error.getMessage())
            );

        } catch (Exception e) {
            log.error("❌ Error processing ride-accepted event: {}", e.getMessage(), e);
        }
    }

    @KafkaListener(topics = "ride-completed", groupId = "notification-service")
    public void handleRideCompleted(ConsumerRecord<String, String> record) {
        try {
            log.info("Received ride-completed event from Kafka");

            RideCompletedEvent event = objectMapper.readValue(
                    record.value(), RideCompletedEvent.class
            );

            log.info("Processing ride-completed event for ride: {}", event.getRideId());

            // Fetch ride details
            fetchRideDetails(event.getRideId()).subscribe(
                    ride -> {
                        // Notification for rider
                        RideNotificationDto riderNotification = RideNotificationDto.builder()
                                .rideId(event.getRideId())
                                .type("RIDE_COMPLETED")
                                .message(String.format("🎉 Ride completed! Total fare: $%.2f. Thank you for riding with us!", event.getFinalFare()))
                                .estimatedFare(event.getFinalFare())
                                .timestamp(System.currentTimeMillis())
                                .build();

                        // Notification for driver
                        RideNotificationDto driverNotification = RideNotificationDto.builder()
                                .rideId(event.getRideId())
                                .type("RIDE_COMPLETED")
                                .message(String.format("💰 Ride completed! You earned: $%.2f", event.getFinalFare()))
                                .estimatedFare(event.getFinalFare())
                                .timestamp(System.currentTimeMillis())
                                .build();

                        // Send to both rider and driver
                        sseNotificationService.sendNotificationToUser(ride.getRiderId(), riderNotification);
                        sseNotificationService.sendNotificationToUser(ride.getDriverId(), driverNotification);

                        log.info("✅ Sent ride-completed notifications to rider and driver via SSE");
                    },
                    error -> log.error("Error fetching ride details: {}", error.getMessage())
            );

        } catch (Exception e) {
            log.error("Error processing ride-completed event: {}", e.getMessage(), e);
        }
    }

        private Mono<List<String>> fetchNearbyDrivers(double latitude, double longitude, double radiusKm) {
            return webClientBuilder.build()
                    .post()
                    .uri("http://location-service/api/locations/nearby-drivers")
                    .bodyValue(new NearbyDriversRequest(latitude, longitude, radiusKm))
                    .retrieve()
                    .bodyToFlux(DriverLocationResponse.class)
                    .map(DriverLocationResponse::getDriverId)
                    .collect(Collectors.toList())
                    .doOnSuccess(drivers -> log.debug("Fetched {} nearby drivers from Location Service", drivers.size()))
                    .doOnError(error -> log.error("Error fetching nearby drivers: {}", error.getMessage()));
        }

        /**
         * Fetch ride details from Ride Service
         */
        public Mono<RideDetailsResponse> fetchRideDetails(String rideId) {
            return webClientBuilder.build()
                    .get()
                    .uri("http://ride-service/api/rides/" + rideId)
                    .retrieve()
                    .bodyToMono(RideDetailsResponse.class)
                    .doOnSuccess(ride -> log.debug("Fetched ride details for ride: {}", rideId))
                    .doOnError(error -> log.error("Error fetching ride details: {}", error.getMessage()));
        }

    // DTOs for service communication
    @Getter
    public static class NearbyDriversRequest {
        private double latitude;
        private double longitude;
        private double radiusKm;

        public NearbyDriversRequest(double latitude, double longitude, double radiusKm) {
            this.latitude = latitude;
            this.longitude = longitude;
            this.radiusKm = radiusKm;
        }

    }

    @Setter
    @Getter
    public static class DriverLocationResponse {
        private String driverId;
    }

    @Setter
    @Getter
    public static class RideDetailsResponse {
        private String riderId;
        private String driverId;
    }
}