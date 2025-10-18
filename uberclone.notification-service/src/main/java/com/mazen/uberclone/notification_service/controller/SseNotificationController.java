package com.mazen.uberclone.notification_service.controller;


import com.mazen.uberclone.notification_service.sse.SseConnectionManager;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Sinks;

import java.time.Duration;
import java.util.Map;

@Tag(name = "Server Sent Notifications", description = "Connection operations")
@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
@Slf4j
public class SseNotificationController {

    private final SseConnectionManager connectionManager;

    // SSE endpoint for drivers to receive real-time notifications
    @Operation(summary = "endpoint to open server sent events stream by user id")
    @GetMapping(value = "/stream/{userId}", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> streamNotifications(@PathVariable String userId) {
        log.info("SSE connection request from user: {}", userId);

        // Create a sink for this user
        Sinks.Many<String> sink = Sinks.many().multicast().onBackpressureBuffer();

        // Register the connection
        connectionManager.addConnection(userId, sink);

        // Send initial connection confirmation
        sink.tryEmitNext("data: {\"type\":\"CONNECTION_ESTABLISHED\",\"userId\":\"" + userId + "\",\"timestamp\":" + System.currentTimeMillis() + "}\n\n");

        // Create heartbeat flux (every 30 seconds to keep connection alive)
        Flux<String> heartbeat = Flux.interval(Duration.ofSeconds(30))
                .map(tick -> "data: {\"type\":\"HEARTBEAT\",\"timestamp\":" + System.currentTimeMillis() + "}\n\n")
                .doOnNext(msg -> log.debug("Sending heartbeat to user: {}", userId));
        // Merge user notifications with heartbeat
        return Flux.merge(sink.asFlux(), heartbeat)
                .doFinally(signal -> {
                    log.info("SSE connection cancelled ({}) for user: {}", signal, userId);
                    connectionManager.removeConnection(userId);
                });
//                .doOnCancel(() -> {
//                    log.info("SSE connection cancelled for user: {}", userId);
//                    connectionManager.removeConnection(userId);
//                })
//                .doOnComplete(() -> {
//                    log.info("SSE connection completed for user: {}", userId);
//                    connectionManager.removeConnection(userId);
//                })
//                .doOnError(error -> {
//                    log.error("SSE connection error for user {}: {}", userId, error.getMessage());
//                    connectionManager.removeConnection(userId);
//                });
    }

    @Operation(summary = "get all active connections")
    @GetMapping("/status")
    public Map<String,Object> getStatus() {
        return Map.of(
                "activeConnections", connectionManager.getActiveConnectionCount(),
                "status", "operational",
                "timestamp", System.currentTimeMillis()
        );
    }

    @Operation(summary = "Check if a certain user is connected")
    @GetMapping("/user/{userId}/connected")
    public Map<String,Object> checkUserConnection(@PathVariable String userId) {
        return Map.of(
                "userId", userId,
                "connected", connectionManager.isUserConnected(userId),
                "timestamp", System.currentTimeMillis()
        );
    }
}