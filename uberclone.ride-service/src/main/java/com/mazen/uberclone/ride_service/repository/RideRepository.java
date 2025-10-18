package com.mazen.uberclone.ride_service.repository;

import com.mazen.uberclone.ride_service.entity.Ride;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Repository
public interface RideRepository extends ReactiveMongoRepository<Ride, String> {
    Flux<Ride> findByRiderId(String riderId);
    Flux<Ride> findByDriverId(String driverId);
    Mono<Ride> findByIdempotencyKey(String idempotencyKey);
    Flux<Ride> findByStatus(Ride.RideStatus status);
}