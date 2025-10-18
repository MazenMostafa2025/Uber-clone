//package com.mazen.uberclone.ride_service.controller;
//
//import com.mazen.uberclone.ride_service.service.RideStatisticsService;
//import lombok.RequiredArgsConstructor;
//import org.springframework.web.bind.annotation.*;
//import reactor.core.publisher.Mono;
//
//import java.util.Map;
//
//@RestController
//@RequestMapping("/api/rides/statistics")
//@RequiredArgsConstructor
//public class StatisticsController {
//
//    private final RideStatisticsService statisticsService;
//
//    @GetMapping("/rider")
//    public Mono<Map<String, Object>> getRiderStats(
//            @RequestHeader("X-User-Id") String riderId) {
//        return statisticsService.getRiderStatistics(riderId);
//    }
//
//    @GetMapping("/driver")
//    public Mono<Map<String, Object>> getDriverStats(
//            @RequestHeader("X-User-Id") String driverId) {
//        return statisticsService.getDriverStatistics(driverId);
//    }
//}