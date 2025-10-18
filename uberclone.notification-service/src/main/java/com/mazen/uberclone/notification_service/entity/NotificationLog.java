//package com.mazen.uberclone.notification_service.entity;
//import lombok.AllArgsConstructor;
//import lombok.Data;
//import lombok.NoArgsConstructor;
//import org.springframework.data.annotation.Id;
//import org.springframework.data.mongodb.core.mapping.Document;
//
//import java.time.LocalDateTime;
//
//@Document(collection = "notification_logs")
//@Data
//@NoArgsConstructor
//@AllArgsConstructor
//public class NotificationLog {
//
//    @Id
//    private String id;
//    private String recipientId;
//    private String phoneNumber;
//    private String message;
//    private String type;
//    private String status;
//    private String twilioSid;
//    private LocalDateTime sentAt;
//    private String errorMessage;
//}