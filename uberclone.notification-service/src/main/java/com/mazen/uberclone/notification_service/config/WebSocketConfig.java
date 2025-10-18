//package com.mazen.uberclone.notification_service.config;
//
//import com.mazen.uberclone.notification_service.websocket.NotificationWebSocketHandler;
//import lombok.RequiredArgsConstructor;
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//import org.springframework.web.reactive.HandlerMapping;
//import org.springframework.web.reactive.handler.SimpleUrlHandlerMapping;
//import org.springframework.web.reactive.socket.server.support.WebSocketHandlerAdapter;
//
//import java.util.HashMap;
//import java.util.Map;
//
//@Configuration
//@RequiredArgsConstructor
//public class WebSocketConfig {
//
//    private final NotificationWebSocketHandler notificationWebSocketHandler;
//
//    @Bean
//    public HandlerMapping webSocketHandlerMapping() {
//        Map map = new HashMap<>();
//        map.put("/ws/notifications", notificationWebSocketHandler);
//
//        SimpleUrlHandlerMapping handlerMapping = new SimpleUrlHandlerMapping();
//        handlerMapping.setOrder(1);
//        handlerMapping.setUrlMap(map);
//        return handlerMapping;
//    }
//
//    @Bean
//    public WebSocketHandlerAdapter handlerAdapter() {
//        return new WebSocketHandlerAdapter();
//    }
//}