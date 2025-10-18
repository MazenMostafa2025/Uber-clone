//package com.mazen.uberclone.notification_service.websocket;
//
//
//
//import com.fasterxml.jackson.databind.ObjectMapper;
//import lombok.RequiredArgsConstructor;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.stereotype.Component;
//import org.springframework.web.reactive.socket.WebSocketHandler;
//import org.springframework.web.reactive.socket.WebSocketMessage;
//import org.springframework.web.reactive.socket.WebSocketSession;
//import reactor.core.publisher.Flux;
//import reactor.core.publisher.Mono;
//import reactor.core.publisher.Sinks;
//
//import java.time.Duration;
//import java.util.Map;
//
//@Component
//@RequiredArgsConstructor
//@Slf4j
//public class NotificationWebSocketHandler implements WebSocketHandler {
//
//    private final WebSocketConnectionManager connectionManager;
//    private final ObjectMapper objectMapper;
//
//    @Override
//    public Mono handle(WebSocketSession session) {
//        // Extract userId from query params or headers
//        String userId = extractUserId(session);
//
//        if (userId == null) {
//            log.warn("WebSocket connection rejected: No userId provided");
//            return session.close();
//        }
//
//        log.info("WebSocket connection established for user: {}", userId);
//
//        // Create a sink for this connection
//        Sinks.Many sink = Sinks.many().multicast().onBackpressureBuffer();
//
//        // Register connection
//        connectionManager.addConnection(userId, sink, session);
//
//        // Send initial connection success message
//        sink.tryEmitNext(createConnectionMessage(userId));
//
//        // Handle incoming messages (heartbeat/ping)
//        Flux input = session.receive()
//                .map(WebSocketMessage::getPayloadAsText)
//                .doOnNext(msg -> log.debug("Received from {}: {}", userId, msg))
//                .doOnError(error -> log.error("Error receiving message from {}: {}", userId, error.getMessage()))
//                .doFinally(signalType -> {
//                    log.info("WebSocket connection closed for user: {} - {}", userId, signalType);
//                    connectionManager.removeConnection(userId);
//                });
//
//        // Send outgoing messages from sink
//        Flux output = sink.asFlux()
//                .map(session::textMessage)
//                .doOnError(error -> log.error("Error sending message to {}: {}", userId, error.getMessage()));
//
//        // Send periodic heartbeat to keep connection alive
//        Flux heartbeat = Flux.interval(Duration.ofSeconds(30))
//                .map(tick -> session.textMessage("{\"type\":\"HEARTBEAT\",\"timestamp\":" + System.currentTimeMillis() + "}"))
//                .doOnNext(msg -> log.debug("Sending heartbeat to user: {}", userId));
//
//        // Merge output and heartbeat
//        Flux combined = Flux.merge(output, heartbeat);
//
//        // Keep input subscription alive but send combined output
//        return session.send(combined)
//                .and(input.then());
//    }
//
//    private String extractUserId(WebSocketSession session) {
//        // Extract from query parameter: ws://localhost:8083/ws/notifications?userId=abc123
//        Map queryParams = session.getHandshakeInfo()
//                .getUri()
//                .getQuery() != null ?
//                parseQueryString(session.getHandshakeInfo().getUri().getQuery()) :
//                Map.of();
//
//        String userId = queryParams.get("userId");
//
//        // Alternatively, extract from headers if you prefer
//        // String userId = session.getHandshakeInfo().getHeaders().getFirst("X-User-Id");
//
//        return userId;
//    }
//
//    private Map parseQueryString(String query) {
//        Map params = new java.util.HashMap<>();
//        String[] pairs = query.split("&");
//        for (String pair : pairs) {
//            String[] keyValue = pair.split("=");
//            if (keyValue.length == 2) {
//                params.put(keyValue[0], keyValue[1]);
//            }
//        }
//        return params;
//    }
//
//    private String createConnectionMessage(String userId) {
//        try {
//            Map message = Map.of(
//                    "type", "CONNECTION_ESTABLISHED",
//                    "userId", userId,
//                    "timestamp", System.currentTimeMillis(),
//                    "message", "WebSocket connection established successfully"
//            );
//            return objectMapper.writeValueAsString(message);
//        } catch (Exception e) {
//            log.error("Error creating connection message", e);
//            return "{\"type\":\"CONNECTION_ESTABLISHED\",\"status\":\"success\"}";
//        }
//    }
//}