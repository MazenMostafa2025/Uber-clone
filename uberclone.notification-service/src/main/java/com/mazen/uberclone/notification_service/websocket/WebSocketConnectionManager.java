//package com.mazen.uberclone.notification_service.websocket;
//
//
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.stereotype.Component;
//import org.springframework.web.reactive.socket.WebSocketSession;
//import reactor.core.publisher.Mono;
//import reactor.core.publisher.Sinks;
//
//import java.util.Map;
//import java.util.concurrent.ConcurrentHashMap;
//
//@Component
//@Slf4j
//public class WebSocketConnectionManager {
//
//    // Store active WebSocket connections: userId -> Sink
//    private final Map<String,Object> userConnections = new ConcurrentHashMap<>();
//
//    // Store sessions for cleanup
//    private final Map<String,Object> userSessions = new ConcurrentHashMap<>();
//
//    public void addConnection(String userId, Sinks.Many sink, WebSocketSession session) {
//        userConnections.put(userId, sink);
//        userSessions.put(userId, session);
//        log.info("WebSocket connection added for user: {}", userId);
//        log.info("Total active connections: {}", userConnections.size());
//    }
//
//    public void removeConnection(String userId) {
//        userConnections.remove(userId);
//        userSessions.remove(userId);
//        log.info("WebSocket connection removed for user: {}", userId);
//        log.info("Total active connections: {}", userConnections.size());
//    }
//
//    public Mono sendToUser(String userId, String message) {
//        Sinks.Many sink = (Sinks.Many) userConnections.get(userId);
//
//        if (sink != null) {
//            log.info("Sending notification to user {}: {}", userId, message);
//            sink.tryEmitNext(message);
//            return Mono.empty();
//        } else {
//            log.warn("No active WebSocket connection for user: {}", userId);
//            return Mono.empty();
//        }
//    }
//
//    public boolean isUserConnected(String userId) {
//        return userConnections.containsKey(userId);
//    }
//
//    public int getActiveConnectionCount() {
//        return userConnections.size();
//    }
//}