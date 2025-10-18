//package com.mazen.uberclone.notification_service.service;
//
//import com.mazen.uberclone.event.NotificationEvent;
//import lombok.Getter;
//import lombok.RequiredArgsConstructor;
//import lombok.Setter;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.stereotype.Service;
//import org.springframework.web.reactive.function.client.WebClient;
//import reactor.core.publisher.Mono;
//
//@Service
//@RequiredArgsConstructor
//@Slf4j
//public class NotificationService {
//
//    private final TwilioNotificationService twilioService;
//    private final WebClient.Builder webClientBuilder;
//
//    public Mono<?> processNotification(NotificationEvent event) {
//        // Fetch user phone number if not provided
//        return (event.getPhoneNumber() != null
//                ? Mono.just(event.getPhoneNumber())
//                : fetchUserPhoneNumber(event.getRecipientId()))
//                .flatMap(phoneNumber -> {
//                    String message = buildMessage(event);
//                    return twilioService.sendWhatsAppNotification(
//                            event.getRecipientId(),
//                            phoneNumber,
//                            message,
//                            event.getType().name()
//                    );
//                })
//                .doOnError(e -> log.error("Error processing notification: {}", ((Throwable)e).getMessage()));
//    }
//
//    private Mono<String> fetchUserPhoneNumber(String userId) {
//        return webClientBuilder.build()
//                .get()
//                .uri("http://user-service/api/users/" + userId)
//                .retrieve()
//                .bodyToMono(UserResponse.class)
//                .map(UserResponse::getPhoneNumber)
//                .doOnError(e -> log.error("Failed to fetch user phone: {}", e.getMessage()));
//    }
//
//    private String buildMessage(NotificationEvent event) {
//        return switch (event.getType()) {
//            case RIDE_REQUEST -> "🚗 New ride request nearby! Check your app to accept.";
//            case RIDE_ACCEPTED -> "✅ Your ride has been accepted! Driver is on the way.";
//            case RIDE_COMPLETED -> "🎉 Ride completed! Thank you for using our service.";
//            case OTP -> event.getMessage();
//        };
//    }
//
//    @Setter
//    @Getter
//    private static class UserResponse {
//        private String phoneNumber;
//
//    }
//}