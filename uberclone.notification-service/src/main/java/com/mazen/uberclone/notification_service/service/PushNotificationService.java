//package com.mazen.uberclone.notification_service.service;
//
//
//import com.fasterxml.jackson.databind.ObjectMapper;
//import com.mazen.uberclone.notification_service.dto.RideNotificationDto;
//import com.mazen.uberclone.notification_service.websocket.WebSocketConnectionManager;
//import lombok.RequiredArgsConstructor;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.stereotype.Service;
//import reactor.core.publisher.Mono;
//
//import java.util.List;
//
//@Service
//@RequiredArgsConstructor
//@Slf4j
//public class PushNotificationService {
//
//    private final WebSocketConnectionManager connectionManager;
//    private final ObjectMapper objectMapper;
//
//    /**
//     * Send real-time notification to a specific user via WebSocket
//     */
//    public Mono sendNotificationToUser(String userId, RideNotificationDto notification) {
//        try {
//            String message = objectMapper.writeValueAsString(notification);
//
//            if (connectionManager.isUserConnected(userId)) {
//                log.info("Sending push notification to user {} via WebSocket", userId);
//                return connectionManager.sendToUser(userId, message);
//            } else {
//                log.warn("User {} is not connected via WebSocket. Notification not delivered.", userId);
//                // Here you could store the notification for later retrieval
//                // or send via alternative channel (FCM, APNS, SMS)
//                return Mono.empty();
//            }
//        } catch (Exception e) {
//            log.error("Error sending notification to user {}: {}", userId, e.getMessage());
//            return Mono.error(e);
//        }
//    }
//
//    /**
//     * Send notification to multiple users (e.g., nearby drivers)
//     */
//    public Mono sendNotificationToMultipleUsers(List userIds, RideNotificationDto notification) {
//        return Mono.fromRunnable(() -> {
//            userIds.forEach(userId -> {
//                sendNotificationToUser(userId, notification).subscribe();
//            });
//        });
//    }
//
//    /**
//     * Check if user is connected via WebSocket
//     */
//    public boolean isUserOnline(String userId) {
//        return connectionManager.isUserConnected(userId);
//    }
//
//    /**
//     * Get count of active WebSocket connections
//     */
//    public int getActiveConnectionsCount() {
//        return connectionManager.getActiveConnectionCount();
//    }
//}