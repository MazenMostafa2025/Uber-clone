package com.mazen.uberclone.notification_service.sse;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Sinks;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
@Slf4j
public class SseConnectionManager {

    // Store SSE sinks per user: userId -> Sink
    private final Map<String, Sinks.Many<String>> userSinks = new ConcurrentHashMap<>();

    public void addConnection(String userId, Sinks.Many<String> sink) {
        userSinks.put(userId, sink);
        log.info("SSE connection added for user: {}. Total connections: {}", userId, userSinks.size());
    }

    public void removeConnection(String userId) {
        userSinks.remove(userId);
        log.info("SSE connection removed for user: {}. Total connections: {}", userId, userSinks.size());
    }

    public boolean sendToUser(String userId, String message) {
        Sinks.Many<String> sink = userSinks.get(userId);

        if (sink == null) {
            log.warn("No SSE connection found for user: {}", userId);
            return false;
        }
        try {
            // SSE format: "data: \n\n"
            Sinks.EmitResult result = sink.tryEmitNext("data: " + message + "\n\n");

            if (result.isSuccess()) {
                log.info("SSE notification sent to user: {}", userId);
                return true;
            }
            if (result == Sinks.EmitResult.FAIL_TERMINATED) {
                userSinks.remove(userId);
                log.warn("Removed disconnected SSE sink for user: {}", userId);
            }
            log.warn("Failed to send SSE notification to user: {}. Result: {}", userId, result);
            return false;
        } catch (Exception e) {
            log.error("Error sending SSE notification to user {}: {}", userId, e.getMessage());
            return false;
        }
    }

    public boolean isUserConnected(String userId) {
        return userSinks.containsKey(userId);
    }

    public int getActiveConnectionCount() {
        return userSinks.size();
    }

    public void sendToMultipleUsers(List<String> userIds, String message) {
        userIds.forEach(userId -> sendToUser(userId, message));
        log.info("SSE notification sent to {} users", userIds.size());
    }
}