package com.mazen.uberclone.notification_service.service;


import com.fasterxml.jackson.databind.ObjectMapper;
import com.mazen.uberclone.notification_service.dto.RideNotificationDto;
import com.mazen.uberclone.notification_service.sse.SseConnectionManager;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class SseNotificationService {

    private final SseConnectionManager connectionManager;
    private final ObjectMapper objectMapper;

    public void sendNotificationToUser(String userId, RideNotificationDto notification) {
        try {
            String jsonMessage = objectMapper.writeValueAsString(notification);

            boolean sent = connectionManager.sendToUser(userId, jsonMessage);

            if (sent) {
                log.info("Successfully sent notification to user {} via SSE", userId);
            } else {
                log.warn("User {} is not connected via SSE. Notification not delivered.", userId);
                // Here you could:
                // 1. Store notification in database for later retrieval
                // 2. Send SMS/WhatsApp as fallback
                // 3. Queue for retry
            }
        } catch (Exception e) {
            log.error("Error sending SSE notification to user {}: {}", userId, e.getMessage(), e);
        }
    }

    public void sendNotificationToMultipleUsers(List<String> userIds, RideNotificationDto notification) {
        try {
            String jsonMessage = objectMapper.writeValueAsString(notification);

            int onlineCount = 0;
            int offlineCount = 0;

            for (String userId : userIds) {
                if (connectionManager.isUserConnected(userId)) {
                    connectionManager.sendToUser(userId, jsonMessage);
                    onlineCount++;
                } else {
                    offlineCount++;
                    log.debug("User {} is offline, skipping SSE notification", userId);
                }
            }

            log.info("Sent SSE notifications: {} online, {} offline out of {} total users",
                    onlineCount, offlineCount, userIds.size());

        } catch (Exception e) {
            log.error("Error sending SSE notifications to multiple users: {}", e.getMessage(), e);
        }
    }

    /**
     * Check if user is online (connected via SSE)
     */
    public boolean isUserOnline(String userId) {
        return connectionManager.isUserConnected(userId);
    }

    /**
     * Get count of active SSE connections
     */
    public int getActiveConnectionsCount() {
        return connectionManager.getActiveConnectionCount();
    }
}