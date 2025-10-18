//package com.mazen.uberclone.ride_service.service;
//
//import com.mazen.uberclone.ride_service.entity.Ride;
//import com.mazen.uberclone.ride_service.repository.RideRepository;
//import lombok.RequiredArgsConstructor;
//import org.springframework.stereotype.Service;
//import reactor.core.publisher.Mono;
//
//import java.util.HashMap;
//import java.util.Map;
//
//@Service
//@RequiredArgsConstructor
//public class RideStatisticsService {
//
//    private final RideRepository rideRepository;
//
//    public Mono<Map<String, Object>> getRiderStatistics(String riderId) {
//        return rideRepository.findByRiderId(riderId)
//                .collectList()
//                .map(rides -> {
//                    Map<String, Object> stats = new HashMap<>();
//                    stats.put("totalRides", rides.size());
//                    stats.put("completedRides",
//                            rides.stream()
//                                    .filter(r -> r.getStatus() == Ride.RideStatus.COMPLETED)
//                                    .count());
//                    stats.put("totalSpent",
//                            rides.stream()
//                                    .filter(r -> r.getFinalFare() != null)
//                                    .mapToDouble(Ride::getFinalFare)
//                                    .sum());
//                    stats.put("averageFare",
//                            rides.stream()
//                                    .filter(r -> r.getFinalFare() != null)
//                                    .mapToDouble(Ride::getFinalFare)
//                                    .average()
//                                    .orElse(0.0));
//                    return stats;
//                });
//    }
//
//    public Mono<Map<String, Object>> getDriverStatistics(String driverId) {
//        return rideRepository.findByDriverId(driverId)
//                .collectList()
//                .map(rides -> {
//                    Map<String, Object> stats = new HashMap<>();
//                    stats.put("totalRides", rides.size());
//                    stats.put("completedRides",
//                            rides.stream()
//                                    .filter(r -> r.getStatus() == Ride.RideStatus.COMPLETED)
//                                    .count());
//                    stats.put("totalEarnings",
//                            rides.stream()
//                                    .filter(r -> r.getFinalFare() != null)
//                                    .mapToDouble(Ride::getFinalFare)
//                                    .sum());
//                    stats.put("averageFare",
//                            rides.stream()
//                                    .filter(r -> r.getFinalFare() != null)
//                                    .mapToDouble(Ride::getFinalFare)
//                                    .average()
//                                    .orElse(0.0));
//                    return stats;
//                });
//    }
//}