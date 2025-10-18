package com.mazen.uberclone.ride_service.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mazen.uberclone.event.RideAcceptedEvent;
import com.mazen.uberclone.event.RideCompletedEvent;
import com.mazen.uberclone.event.RideRequestedEvent;
import com.mazen.uberclone.ride_service.dto.RideAcceptDto;
import com.mazen.uberclone.ride_service.dto.RideRequestDto;
import com.mazen.uberclone.ride_service.entity.OutboxEvent;
import com.mazen.uberclone.ride_service.entity.Ride;
import com.mazen.uberclone.ride_service.repository.OutboxEventRepository;
import com.mazen.uberclone.ride_service.repository.RideRepository;
//import com.mazen.uberclone.ride_service.grpc.RideMatchingService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class RideService {

    private final RideRepository rideRepository;
    private final OutboxEventRepository outboxRepository;
    private final FareCalculationService fareCalculationService;
    private final ObjectMapper objectMapper;
//    private final RideMatchingService rideMatchingService;

    @Transactional
    public Mono<Ride> requestRide(String riderId, RideRequestDto request) {
        // Check idempotency
        return rideRepository.findByIdempotencyKey(request.getIdempotencyKey())
                .switchIfEmpty(
                        Mono.defer(() -> {
                            Double estimatedFare = fareCalculationService.calculateFare(
                                    request.getPickupLocation(),
                                    request.getDropLocation()
                            );

                            Double distance = fareCalculationService.calculateDistance(
                                    request.getPickupLocation().getLatitude(),
                                    request.getPickupLocation().getLongitude(),
                                    request.getDropLocation().getLatitude(),
                                    request.getDropLocation().getLongitude()
                            );

                            Ride ride = new Ride();
                            ride.setId(UUID.randomUUID().toString());
                            ride.setRiderId(riderId);
                            ride.setPickupLocation(request.getPickupLocation());
                            ride.setDropLocation(request.getDropLocation());
                            ride.setEstimatedFare(estimatedFare);
                            ride.setDistanceKm(distance);
                            ride.setStatus(Ride.RideStatus.REQUESTED);
                            ride.setIdempotencyKey(request.getIdempotencyKey());

                            return rideRepository.save(ride)
                                    .flatMap(savedRide -> {
                                        // Create outbox event for Saga pattern
                                        RideRequestedEvent event = new RideRequestedEvent(
                                                savedRide.getId(),
                                                savedRide.getRiderId(),
                                                savedRide.getPickupLocation(),
                                                savedRide.getDropLocation(),
                                                savedRide.getEstimatedFare(),
                                                savedRide.getDistanceKm(),
                                                savedRide.getRequestedAt(),
                                                savedRide.getIdempotencyKey()
                                        );

                                        return createOutboxEvent(
                                                savedRide.getId(),
                                                "RideRequestedEvent",
                                                event
                                        )
//                                                .then(
//                                                rideMatchingService.notifyNearbyDrivers(
//                                                        savedRide.getId(),
//                                                        savedRide.getPickupLocation(),
//                                                        savedRide.getEstimatedFare(),
//                                                        5.0 // 5km radius
//                                                ).collectList())
                                                .thenReturn(savedRide);
                                    });
                        })
                );
    }

    @Transactional
    public Mono<Ride> acceptRide(String driverId, RideAcceptDto request) {
        return rideRepository.findById(request.getRideId())
                .filter(ride -> ride.getStatus() == Ride.RideStatus.REQUESTED)
                .flatMap(ride -> {
                    ride.setDriverId(driverId);
                    ride.setStatus(Ride.RideStatus.ACCEPTED);
                    ride.setAcceptedAt(LocalDateTime.now());

                    return rideRepository.save(ride)
                            .flatMap(savedRide -> {
                                RideAcceptedEvent event = new RideAcceptedEvent(
                                        savedRide.getId(),
                                        savedRide.getDriverId(),
                                        savedRide.getAcceptedAt()
                                );

                                return createOutboxEvent(
                                        savedRide.getId(),
                                        "RideAcceptedEvent",
                                        event
                                ).thenReturn(savedRide);
                            });
                })
                .switchIfEmpty(Mono.error(new RuntimeException("Ride not found or already accepted")));
    }

    @Transactional
    public Mono<Ride> startRide(String rideId) {
        return rideRepository.findById(rideId)
                .filter(ride -> ride.getStatus() == Ride.RideStatus.ACCEPTED)
                .flatMap(ride -> {
                    ride.setStatus(Ride.RideStatus.STARTED);
                    ride.setStartedAt(LocalDateTime.now());
                    return rideRepository.save(ride);
                })
                .switchIfEmpty(Mono.error(new RuntimeException("Ride not found or not in accepted state")));
    }

    @Transactional
    public Mono<Ride> completeRide(String rideId) {
        return rideRepository.findById(rideId)
                .filter(ride -> ride.getStatus() == Ride.RideStatus.STARTED)
                .flatMap(ride -> {
                    ride.setStatus(Ride.RideStatus.COMPLETED);
                    ride.setCompletedAt(LocalDateTime.now());
                    ride.setFinalFare(ride.getEstimatedFare());

                    return rideRepository.save(ride)
                            .flatMap(savedRide -> {
                                RideCompletedEvent event = new RideCompletedEvent(
                                        savedRide.getId(),
                                        savedRide.getFinalFare(),
                                        savedRide.getCompletedAt()
                                );

                                return createOutboxEvent(
                                        savedRide.getId(),
                                        "RideCompletedEvent",
                                        event
                                ).thenReturn(savedRide);
                            });
                })
                .switchIfEmpty(Mono.error(new RuntimeException("Ride not found or not started")));
    }

    public Flux<Ride> getRidesByRider(String riderId) {
        return rideRepository.findByRiderId(riderId);
    }

    public Flux<Ride> getRidesByDriver(String driverId) {
        return rideRepository.findByDriverId(driverId);
    }

    public Mono<Ride> getRideById(String rideId) {
        return rideRepository.findById(rideId);
    }

    private Mono<OutboxEvent> createOutboxEvent(String aggregateId, String eventType, Object payload) {
        try {
            OutboxEvent outboxEvent = new OutboxEvent();
            outboxEvent.setId(UUID.randomUUID().toString());
            outboxEvent.setAggregateId(aggregateId);
            outboxEvent.setEventType(eventType);
            outboxEvent.setPayload(objectMapper.writeValueAsString(payload));

            return outboxRepository.save(outboxEvent);
        } catch (Exception e) {
            return Mono.error(e);
        }
    }
}