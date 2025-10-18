package com.mazen.uberclone.location_service.controller;

import com.mazen.uberclone.location_service.dto.DriverLocation;
import com.mazen.uberclone.location_service.dto.NearbyDriversRequest;
import com.mazen.uberclone.location_service.service.LocationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/locations")
@Tag(name = "Location", description = "driver location operations")
@RequiredArgsConstructor
public class LocationController {

    private final LocationService locationService;

    @Operation(summary = "Update driver location using header obtained from jwt auth filter on gateway")
    @PostMapping("/driver/update")
    public Mono<String> updateDriverLocation(
            @RequestHeader("X-User-Id") String driverId,
            @RequestParam Double latitude,
            @RequestParam Double longitude,
            @RequestParam(defaultValue = "true") Boolean isAvailable) {
        return locationService.updateDriverLocation(driverId, latitude, longitude, isAvailable)
                .map(result -> "Location updated successfully");
    }

    @Operation(summary = "get nearby drivers of a certain location by radius")
    @PostMapping("/nearby-drivers")
    public Flux<DriverLocation> getNearbyDrivers(@RequestBody NearbyDriversRequest request) {
        return locationService.findNearbyAvailableDrivers(request);
    }

    @Operation(summary = "Get driver location by driver id")
    @GetMapping("/driver/{driverId}")
    public Mono<DriverLocation> getDriverLocation(@PathVariable String driverId) {
        return locationService.getDriverInfo(driverId);
    }

    @Operation(summary = "delete a driver by driver id")
    @DeleteMapping("/driver/{driverId}")
    public Mono<String> removeDriverLocation(@PathVariable String driverId) {
        return locationService.removeDriverLocation(driverId)
                .map(removed -> removed ? "Location removed" : "Location not found");
    }
}