package com.mazen.uberclone.ride_service.controller;

import com.mazen.uberclone.ride_service.dto.RideAcceptDto;
import com.mazen.uberclone.ride_service.dto.RideRequestDto;
import com.mazen.uberclone.ride_service.entity.Ride;
import com.mazen.uberclone.ride_service.service.RideService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Tag(name = "Ride", description = "Ride operations")
@RestController
@RequestMapping("/api/rides")
@RequiredArgsConstructor
public class RideController {

    private final RideService rideService;

    @Operation(summary = "request a ride with pickup location and drop location")
    @PostMapping("/request")
    public Mono<Ride> requestRide(
            @RequestHeader("X-User-Id") String riderId,
            @RequestBody RideRequestDto request) {
        return rideService.requestRide(riderId, request);
    }

    @Operation(summary = "accept a ride by ride id with driver id in the header attached by the gateway auth jwt auth filter")
    @PostMapping("/accept")
    public Mono<Ride> acceptRide(
            @RequestHeader("X-User-Id") String driverId,
            @RequestBody RideAcceptDto request) {
        return rideService.acceptRide(driverId, request);
    }

    @Operation(summary = "endpoint to change status of a ride to started")
    @PostMapping("/{rideId}/start")
    public Mono<Ride> startRide(@PathVariable String rideId) {
        return rideService.startRide(rideId);
    }

    @Operation(summary = "endpoint to change status of a ride to completed")
    @PostMapping("/{rideId}/complete")
    public Mono<Ride> completeRide(@PathVariable String rideId) {
        return rideService.completeRide(rideId);
    }

    @Operation(summary = "Get all rides done by a rider")
    @GetMapping("/rider")
    public Flux<Ride> getRiderRides(@RequestHeader("X-User-Id") String riderId) {
        return rideService.getRidesByRider(riderId);
    }

    @Operation(summary = "Get all rides done by a driver")
    @GetMapping("/driver")
    public Flux<Ride> getDriverRides(@RequestHeader("X-User-Id") String driverId) {
        return rideService.getRidesByDriver(driverId);
    }

    @Operation(summary = "Get certain ride details")
    @GetMapping("/{rideId}")
    public Mono<Ride> getRideById(@PathVariable String rideId) {
        return rideService.getRideById(rideId);
    }
}