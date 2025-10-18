package com.mazen.uberclone.apigateway.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

import java.util.Map;

@RestController
@RequestMapping("/fallback")
public class FallbackController {

    @GetMapping("/user-service")
    public Mono<Map<String,String>> userServiceFallback() {
        // Log the error
        System.err.println("=== FALLBACK TRIGGERED FOR USER-SERVICE ===");
        return Mono.just(Map.of(
                "error", "User service is temporarily unavailable. Please try again later."
        ));
    }

    @GetMapping("/ride-service")
    public Mono<Map<String,String>> rideServiceFallback() {
        System.err.println("=== FALLBACK TRIGGERED FOR RIDE-SERVICE ===");
        return Mono.just(Map.of(
                "error", "Ride service is temporarily unavailable. Please try again later."
        ));
    }

    @GetMapping("/location-service")
    public Mono<Map<String,String>> locationServiceFallback() {
        System.err.println("=== FALLBACK TRIGGERED FOR LOCATION-SERVICE ===");
        return Mono.just(Map.of(
                "error", "Location service is temporarily unavailable. Please try again later."
        ));
    }
}