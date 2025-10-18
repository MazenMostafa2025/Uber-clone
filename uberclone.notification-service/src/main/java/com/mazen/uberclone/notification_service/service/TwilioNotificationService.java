//package com.mazen.uberclone.notification_service.service;
//
//import com.twilio.Twilio;
//import com.twilio.rest.api.v2010.account.Message;
//import com.twilio.type.PhoneNumber;
//import com.mazen.uberclone.notification_service.entity.NotificationLog;
//import com.mazen.uberclone.notification_service.repository.NotificationLogRepository;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.stereotype.Service;
//import reactor.core.publisher.Mono;
//
//import java.time.LocalDateTime;
//import java.util.UUID;
//
//@Service
//@Slf4j
//public class TwilioNotificationService {
//
//    @Value("${twilio.account-sid}")
//    private String accountSid;
//
//    @Value("${twilio.auth-token}")
//    private String authToken;
//
//    @Value("${twilio.whatsapp-number}")
//    private String whatsappNumber;
//
//    private final NotificationLogRepository notificationLogRepository;
//    private boolean initialized = false;
//
//    public TwilioNotificationService(NotificationLogRepository notificationLogRepository) {
//        this.notificationLogRepository = notificationLogRepository;
//    }
//
//    private void initTwilio() {
//        if (!initialized) {
//            Twilio.init(accountSid, authToken);
//            initialized = true;
//        }
//    }
//
//    public Mono<NotificationLog> sendWhatsAppNotification(
//            String recipientId,
//            String phoneNumber,
//            String messageText,
//            String type) {
//
//        NotificationLog notificationLog = new NotificationLog();
//        notificationLog.setId(UUID.randomUUID().toString());
//        notificationLog.setRecipientId(recipientId);
//        notificationLog.setPhoneNumber(phoneNumber);
//        notificationLog.setMessage(messageText);
//        notificationLog.setType(type);
//        notificationLog.setSentAt(LocalDateTime.now());
//
//        try {
//            initTwilio();
//
//            Message message = Message.creator(
//                    new PhoneNumber("whatsapp:" + phoneNumber),
//                    new PhoneNumber("whatsapp:" + whatsappNumber),
//                    messageText
//            ).create();
//
//            notificationLog.setStatus("SENT");
//            notificationLog.setTwilioSid(message.getSid());
//
//            log.info("WhatsApp notification sent. SID: {}", message.getSid());
//        } catch (Exception e) {
//            notificationLog.setStatus("FAILED");
//            notificationLog.setErrorMessage(e.getMessage());
//            log.error("Failed to send WhatsApp notification: {}", e.getMessage());
//        }
//
//        return notificationLogRepository.save(notificationLog);
//    }
//}