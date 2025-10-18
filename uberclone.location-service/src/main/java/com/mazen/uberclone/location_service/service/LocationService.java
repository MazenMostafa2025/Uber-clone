package com.mazen.uberclone.location_service.service;

import com.mazen.uberclone.location_service.dto.DriverLocation;
import com.mazen.uberclone.location_service.dto.NearbyDriversRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.geo.Circle;
import org.springframework.data.geo.Distance;
//import org.springframework.data.geo.GeoResult;
import org.springframework.data.geo.Point;
import org.springframework.data.redis.connection.RedisGeoCommands;
import org.springframework.data.redis.core.ReactiveRedisTemplate;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class LocationService {

    private final ReactiveRedisTemplate<String, String> redisTemplate;
    private static final String DRIVER_LOCATION_KEY = "driver:locations";
    private static final String DRIVER_INFO_PREFIX = "driver:info:";

    public Mono<Long> updateDriverLocation(String driverId, Double latitude, Double longitude, Boolean isAvailable) {
        Point point = new Point(longitude, latitude);

        return redisTemplate.opsForGeo()
                .add(DRIVER_LOCATION_KEY, point, driverId)
                .flatMap(result -> {
                    // Store additional driver info
                    DriverLocation driverInfo = new DriverLocation(
                            driverId, latitude, longitude, isAvailable, LocalDateTime.now()
                    );

                    return redisTemplate.opsForValue()
                            .set(DRIVER_INFO_PREFIX + driverId,
                                    serializeDriverInfo(driverInfo),
                                    Duration.ofMinutes(30))
                            .thenReturn(result);
                })
                .doOnSuccess(r -> log.info("Updated location for driver: {}", driverId));
    }

    public Flux<DriverLocation> findNearbyAvailableDrivers(NearbyDriversRequest request) {
        Point center = new Point(request.getLongitude(), request.getLatitude());
        Distance radius = new Distance(request.getRadiusKm(), RedisGeoCommands.DistanceUnit.KILOMETERS);
        Circle area = new Circle(center, radius);

        return redisTemplate.opsForGeo()
                .radius(DRIVER_LOCATION_KEY, area)
                .flatMap(geoResult -> {
                    String driverId = geoResult.getContent().getName();
                    return getDriverInfo(driverId);
                })
                .filter(DriverLocation::getIsAvailable)
                .doOnComplete(() -> log.info("Found nearby drivers for location: {}, {}",
                        request.getLatitude(), request.getLongitude()));
    }

    public Mono<DriverLocation> getDriverInfo(String driverId) {
        return redisTemplate.opsForValue()
                .get(DRIVER_INFO_PREFIX + driverId)
                .map(this::deserializeDriverInfo)
                .switchIfEmpty(Mono.just(new DriverLocation(driverId, null, null, false, null)));
    }

    public Mono<Boolean> removeDriverLocation(String driverId) {
        return redisTemplate.opsForGeo()
                .remove(DRIVER_LOCATION_KEY, driverId)
                .flatMap(removed -> redisTemplate.delete(DRIVER_INFO_PREFIX + driverId)
                        .thenReturn(removed > 0));
    }

    private String serializeDriverInfo(DriverLocation info) {
        return String.format("%s|%f|%f|%b|%s",
                info.getDriverId(),
                info.getLatitude(),
                info.getLongitude(),
                info.getIsAvailable(),
                info.getLastUpdated().toString()
        );
    }

    private DriverLocation deserializeDriverInfo(String data) {
        String[] parts = data.split("\\|");
        return new DriverLocation(
                parts[0],
                Double.parseDouble(parts[1]),
                Double.parseDouble(parts[2]),
                Boolean.parseBoolean(parts[3]),
                LocalDateTime.parse(parts[4])
        );
    }
}